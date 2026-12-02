package com.edu.common;

import java.util.List;
import java.util.Locale;

public final class CityCatalog {
    public static final String NATIONAL = "全国";

    public record ProvinceCities(String province, List<String> cities) {
    }

    public static final List<String> HOT_CITIES = List.of(
            NATIONAL, "北京", "上海", "广州", "深圳", "杭州", "成都", "苏州", "南京", "武汉",
            "西安", "天津", "重庆", "长沙", "郑州", "厦门", "青岛", "合肥", "宁波", "福州");

    public static final List<ProvinceCities> PROVINCES = List.of(
            new ProvinceCities("直辖市", List.of("北京", "上海", "天津", "重庆")),
            new ProvinceCities("广东", List.of("广州", "深圳", "东莞", "佛山", "珠海", "中山", "惠州", "汕头")),
            new ProvinceCities("江苏", List.of("南京", "苏州", "无锡", "常州", "南通", "扬州", "徐州", "镇江")),
            new ProvinceCities("浙江", List.of("杭州", "宁波", "温州", "嘉兴", "绍兴", "金华", "湖州", "台州")),
            new ProvinceCities("四川", List.of("成都", "绵阳", "德阳", "宜宾", "泸州", "乐山", "南充")),
            new ProvinceCities("湖北", List.of("武汉", "宜昌", "襄阳", "荆州", "黄石", "十堰")),
            new ProvinceCities("湖南", List.of("长沙", "株洲", "湘潭", "衡阳", "岳阳", "常德")),
            new ProvinceCities("河南", List.of("郑州", "洛阳", "开封", "许昌", "南阳", "新乡")),
            new ProvinceCities("山东", List.of("济南", "青岛", "烟台", "潍坊", "淄博", "临沂", "威海")),
            new ProvinceCities("福建", List.of("福州", "厦门", "泉州", "漳州", "莆田", "宁德")),
            new ProvinceCities("安徽", List.of("合肥", "芜湖", "蚌埠", "马鞍山", "安庆", "滁州")),
            new ProvinceCities("陕西", List.of("西安", "咸阳", "宝鸡", "渭南", "汉中", "榆林")),
            new ProvinceCities("辽宁", List.of("沈阳", "大连", "鞍山", "抚顺", "锦州", "营口")),
            new ProvinceCities("河北", List.of("石家庄", "唐山", "保定", "廊坊", "邯郸", "秦皇岛")),
            new ProvinceCities("江西", List.of("南昌", "赣州", "九江", "上饶", "宜春", "景德镇")),
            new ProvinceCities("云南", List.of("昆明", "大理", "曲靖", "玉溪", "丽江", "红河")),
            new ProvinceCities("广西", List.of("南宁", "柳州", "桂林", "北海", "玉林", "梧州")),
            new ProvinceCities("贵州", List.of("贵阳", "遵义", "六盘水", "安顺", "毕节")),
            new ProvinceCities("山西", List.of("太原", "大同", "长治", "晋中", "临汾")),
            new ProvinceCities("吉林", List.of("长春", "吉林", "四平", "延边", "通化")),
            new ProvinceCities("黑龙江", List.of("哈尔滨", "齐齐哈尔", "大庆", "牡丹江", "佳木斯")),
            new ProvinceCities("内蒙古", List.of("呼和浩特", "包头", "赤峰", "鄂尔多斯")),
            new ProvinceCities("海南", List.of("海口", "三亚", "儋州")),
            new ProvinceCities("甘肃", List.of("兰州", "天水", "酒泉", "庆阳")),
            new ProvinceCities("新疆", List.of("乌鲁木齐", "克拉玛依", "喀什", "伊犁")),
            new ProvinceCities("宁夏", List.of("银川", "石嘴山", "吴忠")),
            new ProvinceCities("青海", List.of("西宁", "海东")),
            new ProvinceCities("西藏", List.of("拉萨", "日喀则"))
    );

    private CityCatalog() {
    }

    public static String normalizeCity(String city) {
        if (city == null) {
            return "";
        }
        String value = city.trim();
        return value.isBlank() || NATIONAL.equals(value) ? "" : stripCitySuffix(value);
    }

    public static boolean matchesArea(String area, String city) {
        String normalizedCity = normalizeCity(city);
        if (normalizedCity.isBlank()) {
            return true;
        }
        if (area == null || area.isBlank()) {
            return false;
        }
        String normalizedArea = stripCitySuffix(area.trim()).toLowerCase(Locale.ROOT);
        String lowerCity = normalizedCity.toLowerCase(Locale.ROOT);
        return normalizedArea.contains(lowerCity) || lowerCity.contains(normalizedArea);
    }

    private static String stripCitySuffix(String value) {
        if (value != null && value.length() > 1 && value.endsWith("市")) {
            return value.substring(0, value.length() - 1);
        }
        return value == null ? "" : value;
    }
}
