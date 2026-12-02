param(
    [string]$BaseUrl = "http://localhost:8081",
    [string]$CompanyUsername = "role_enterprise_admin",
    [string]$CompanyPassword = "123456",
    [switch]$KeepData
)

$ErrorActionPreference = "Stop"

$script:Passed = 0
$script:Failed = 0
$script:Skipped = 0
$script:WebSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$script:CreatedPoolId = $null

function Write-Step {
    param([string]$Message)
    Write-Host ""
    Write-Host "== $Message =="
}

function Pass {
    param([string]$Message)
    $script:Passed++
    Write-Host "[PASS] $Message" -ForegroundColor Green
}

function Fail {
    param([string]$Message)
    $script:Failed++
    Write-Host "[FAIL] $Message" -ForegroundColor Red
}

function Skip {
    param([string]$Message)
    $script:Skipped++
    Write-Host "[SKIP] $Message" -ForegroundColor Yellow
}

function Request {
    param(
        [ValidateSet("GET", "POST")]
        [string]$Method,
        [string]$Path,
        [hashtable]$Body = $null,
        [Microsoft.PowerShell.Commands.WebRequestSession]$Session = $script:WebSession,
        [int]$Retries = 5
    )

    $uri = "$BaseUrl$Path"
    $lastError = $null
    for ($attempt = 1; $attempt -le $Retries; $attempt++) {
        try {
            if ($Method -eq "GET") {
                return Invoke-WebRequest -UseBasicParsing -Uri $uri -Method Get -WebSession $Session -TimeoutSec 20
            }
            return Invoke-WebRequest -UseBasicParsing -Uri $uri -Method Post -Body $Body -WebSession $Session -TimeoutSec 20
        } catch {
            $lastError = $_
            $response = $_.Exception.Response
            if ($response -and $response.StatusCode) {
                throw "$Method $Path returned HTTP $([int]$response.StatusCode)"
            }
            if ($attempt -lt $Retries) {
                Start-Sleep -Seconds ([Math]::Min(2 * $attempt, 8))
            }
        }
    }
    throw $lastError
}

function Assert-OkPage {
    param(
        [object]$Response,
        [string]$Name,
        [string[]]$RequiredText = @()
    )

    if (-not $Response) {
        Fail "$Name returned no response"
        return $false
    }
    if ($Response.StatusCode -lt 200 -or $Response.StatusCode -ge 400) {
        Fail "$Name status code is $($Response.StatusCode)"
        return $false
    }
    if ($Response.Content -match "Whitelabel Error Page|Permission denied|status=403|type=Forbidden|This application has no explicit mapping for /error") {
        Fail "$Name contains an error page or 403 text"
        return $false
    }
    foreach ($text in $RequiredText) {
        if ($Response.Content -notmatch [regex]::Escape($text)) {
            Fail "$Name does not contain required text: $text"
            return $false
        }
    }
    Pass "$Name returned OK"
    return $true
}

function Assert-NotContains {
    param(
        [string]$Text,
        [string]$Needle,
        [string]$Name
    )

    if ($Text -match [regex]::Escape($Needle)) {
        Fail "$Name should not contain: $Needle"
        return $false
    }
    Pass "$Name does not contain: $Needle"
    return $true
}

function First-Match {
    param(
        [string]$Text,
        [string]$Pattern
    )

    $match = [regex]::Match($Text, $Pattern, "IgnoreCase, Singleline")
    if ($match.Success) {
        return $match.Groups[1].Value
    }
    return $null
}

function Login-EnterpriseAdmin {
    Write-Step "2. Login as enterprise administrator"
    $loginResult = Request -Method POST -Path "/admin/login" -Body @{
        username = $CompanyUsername
        loginName = $CompanyUsername
        password = $CompanyPassword
    }
    if (-not (Assert-OkPage $loginResult "Enterprise admin login result" @("管理控制台"))) {
        throw "Enterprise admin login failed"
    }
    if ($loginResult.Content -match "账号或密码错误|请先登录") {
        throw "Enterprise admin login appears to have failed"
    }
}

function Find-PoolId {
    param(
        [string]$Html,
        [string]$PoolName
    )

    $escapedName = [regex]::Escape($PoolName)
    $patterns = @(
        "href=""[^""]*/admin/talent-pools\?poolId=(\d+)""[^>]*>\s*<b[^>]*>\s*$escapedName\s*</b>",
        "href=""[^""]*/admin/talent-pools\?poolId=(\d+)[^""]*""[\s\S]{0,240}$escapedName",
        "name=""poolId""\s+value=""(\d+)"""
    )
    foreach ($pattern in $patterns) {
        $value = First-Match $Html $pattern
        if ($value) {
            return $value
        }
    }
    return $null
}

Write-Host "Q-ITOffer recruitment smoke test"
Write-Host "BaseUrl : $BaseUrl"
Write-Host "Account : $CompanyUsername"
Write-Host "KeepData: $KeepData"

try {
    Write-Step "1. Check server and admin login page"
    $loginPage = Request -Method GET -Path "/admin/login"
    if (-not (Assert-OkPage $loginPage "Admin login page" @("Q-ITOffer"))) {
        throw "Admin login page failed"
    }

    Login-EnterpriseAdmin

    Write-Step "3. Check enterprise home menu"
    $homePage = Request -Method GET -Path "/admin/home"
    $null = Assert-OkPage $homePage "Admin home page" @("企业管理员", "企业职位管理", "企业人才库")
    $null = Assert-NotContains $homePage.Content "人才简历" "Admin home menu"
    $null = Assert-NotContains $homePage.Content "用户管理" "Enterprise admin menu"

    Write-Step "4. Open recruitment pipeline"
    $pipeline = Request -Method GET -Path "/admin/recruitment/pipeline"
    $null = Assert-OkPage $pipeline "Recruitment pipeline page" @("招聘流程")
    $null = Assert-NotContains $pipeline.Content "未填写姓名" "Recruitment pipeline candidates"

    Write-Step "5. Open application list"
    $applyList = Request -Method GET -Path "/admin/apply/list"
    $null = Assert-OkPage $applyList "Application list page" @("职位申请查看", "IT行业")
    $applicationId = First-Match $applyList.Content "applyId=(\d+)"
    if (-not $applicationId) {
        $applicationId = First-Match $applyList.Content "name=""applyId""\s+value=""(\d+)"""
    }
    if ($applicationId) {
        Pass "Found application id: $applicationId"
    } else {
        Skip "No application id found. Resume detail smoke check will be skipped."
    }

    Write-Step "6. Open talent pool page"
    $talentPage = Request -Method GET -Path "/admin/talent-pools"
    if (-not (Assert-OkPage $talentPage "Talent pool page" @("企业人才库"))) {
        throw "Talent pool page failed"
    }
    $null = Assert-NotContains $talentPage.Content "当前账号未绑定企业" "Talent pool page"
    $null = Assert-NotContains $talentPage.Content "数据加载失败" "Talent pool page"
    $null = Assert-NotContains $talentPage.Content "未填写姓名" "Talent pool candidates"

    Write-Step "7. Create and verify a temporary talent pool"
    $poolName = "auto-smoke-" + (Get-Date -Format "yyyyMMddHHmmss")
    $createPool = Request -Method POST -Path "/admin/talent-pools/pool" -Body @{
        name = $poolName
        description = "created by smoke-test-recruitment.ps1"
        poolType = "STATIC"
    }
    $null = Assert-OkPage $createPool "Create talent pool action"

    $talentPage = Request -Method GET -Path "/admin/talent-pools"
    $null = Assert-OkPage $talentPage "Talent pool page after create" @($poolName)
    $script:CreatedPoolId = Find-PoolId $talentPage.Content $poolName
    if ($script:CreatedPoolId) {
        Pass "Found created talent pool id: $script:CreatedPoolId"
    } else {
        Skip "Could not parse created talent pool id. Cleanup will be skipped unless KeepData is set."
    }

    Write-Step "8. Add candidate to talent pool and open resume detail"
    $candidateId = First-Match $talentPage.Content "name=""candidateId""\s+value=""(\d+)"""
    $candidateApplicationId = First-Match $talentPage.Content "name=""applicationId""\s+value=""(\d+)"""
    if (-not $candidateApplicationId) {
        $candidateApplicationId = $applicationId
    }

    if ($candidateId -and $candidateApplicationId -and $script:CreatedPoolId) {
        $addCandidate = Request -Method POST -Path "/admin/talent-pools/candidate/add" -Body @{
            poolId = $script:CreatedPoolId
            candidateId = $candidateId
            applicationId = $candidateApplicationId
            remark = "smoke test"
            returnTo = "/admin/talent-pools"
        }
        $null = Assert-OkPage $addCandidate "Add candidate to talent pool action"

        $poolDetail = Request -Method GET -Path "/admin/talent-pools?poolId=$script:CreatedPoolId"
        $null = Assert-OkPage $poolDetail "Talent pool detail page" @($poolName)
        $null = Assert-NotContains $poolDetail.Content "未填写姓名" "Talent pool detail candidates"
    } else {
        Skip "No candidate/application/pool id found. Candidate add check skipped."
    }

    if ($candidateApplicationId) {
        $resume = Request -Method GET -Path "/admin/apply/resume?applyId=$candidateApplicationId"
        $null = Assert-OkPage $resume "Apply resume page"
        $null = Assert-NotContains $resume.Content "未填写姓名" "Apply resume page"
    }

    Write-Step "9. Permission smoke check with anonymous session"
    try {
        $anonymousSession = New-Object Microsoft.PowerShell.Commands.WebRequestSession
        $anonymousTalent = Invoke-WebRequest -UseBasicParsing -Uri "$BaseUrl/admin/talent-pools" -Method Get -WebSession $anonymousSession -TimeoutSec 20
        if ($anonymousTalent.Content -match "candidate-talent-card|/admin/talent-pools/candidate/add|企业人才库") {
            Fail "Anonymous user can see talent pool content"
        } elseif ($anonymousTalent.Content -match "admin/login|username|password|登录") {
            Pass "Anonymous admin talent pool request is blocked or redirected to login"
        } else {
            Skip "Anonymous request did not expose talent pool content, but login page text was not detected"
        }
    } catch {
        Pass "Anonymous admin talent pool request is blocked: $($_.Exception.Message)"
    }
}
catch {
    Fail $_.Exception.Message
}
finally {
    if ($script:CreatedPoolId -and -not $KeepData) {
        Write-Step "10. Cleanup temporary talent pool"
        try {
            $cleanup = Request -Method POST -Path "/admin/talent-pools/pool/delete" -Body @{
                poolId = $script:CreatedPoolId
            }
            $null = Assert-OkPage $cleanup "Cleanup talent pool action"
        } catch {
            Skip "Cleanup failed, please delete pool id $script:CreatedPoolId manually: $($_.Exception.Message)"
        }
    }

    Write-Host ""
    Write-Host "Smoke test summary"
    Write-Host "Passed : $script:Passed" -ForegroundColor Green
    Write-Host "Failed : $script:Failed" -ForegroundColor Red
    Write-Host "Skipped: $script:Skipped" -ForegroundColor Yellow

    if ($script:Failed -gt 0) {
        exit 1
    }
    exit 0
}
