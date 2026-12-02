package com.edu.common;

import java.util.List;

/** Shared industry and career category options used by the portal forms. */
public final class CategoryOptions {
    public static final List<String> INDUSTRIES = List.of(
            "软件开发", "人工智能", "大数据", "云计算/DevOps", "网络安全",
            "芯片/半导体", "物联网/嵌入式", "游戏开发", "企业服务/SaaS", "金融科技",
            "电商/互联网平台", "通信/网络设备"
    );

    public static final List<String> CAREERS = List.of(
            "后端开发", "前端开发", "移动开发", "质量保障", "运维/DevOps",
            "数据开发/分析", "算法/AI", "产品/项目", "安全工程", "硬件/嵌入式",
            "UI/UX设计", "技术支持/实施"
    );

    private CategoryOptions() {
    }
}
