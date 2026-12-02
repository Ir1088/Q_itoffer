package com.edu.common;

import java.util.List;

/** Compact homepage career directory. Industry values match the project's company industries. */
public final class JobCategoryCatalog {
    public record Group(String name, String industry, List<String> jobs) {}

    public static final List<Group> GROUPS = List.of(
            group("软件开发", "软件开发", "Java", "C/C++", "Go", "Python", "后端开发", "前端开发"),
            group("人工智能", "人工智能", "算法工程师", "AI工程师", "机器学习", "NLP", "大模型应用"),
            group("大数据", "大数据", "数据开发", "数据仓库", "数据分析师", "BI工程师", "数据治理"),
            group("云计算/DevOps", "云计算/DevOps", "云平台工程师", "DevOps工程师", "SRE", "运维开发", "容器云"),
            group("网络安全", "网络安全", "安全工程师", "攻防安全", "安全运营", "风控安全", "合规安全"),
            group("芯片/半导体", "芯片/半导体", "芯片设计", "验证工程师", "版图工程师", "EDA工程师", "半导体工艺"),
            group("物联网/嵌入式", "物联网/嵌入式", "嵌入式软件工程师", "硬件工程师", "电子工程师", "IoT平台", "单片机开发"),
            group("游戏开发", "游戏开发", "Unity开发", "游戏客户端", "游戏服务端", "游戏质量保障", "技术美术"),
            group("企业服务/SaaS", "企业服务/SaaS", "SaaS产品经理", "CRM实施", "ERP顾问", "售前工程师", "技术支持"),
            group("金融科技", "金融科技", "支付开发", "量化开发", "风控模型", "金融数据", "区块链开发"),
            group("电商/互联网平台", "电商/互联网平台", "电商运营技术", "推荐系统", "搜索工程师", "增长开发", "平台产品"),
            group("通信/网络设备", "通信/网络设备", "通信算法", "网络工程师", "无线通信", "5G工程师", "网络设备研发")
    );

    private static Group group(String name, String industry, String... jobs) {
        return new Group(name, industry, List.of(jobs));
    }

    private JobCategoryCatalog() {}
}
