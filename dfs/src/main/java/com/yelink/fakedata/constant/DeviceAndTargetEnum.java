package com.yelink.fakedata.constant;

/**
 * @author xiong
 * @Date 2021/7/14 20:12
 */
public enum DeviceAndTargetEnum {
    /**
     *
     */
    PYZZA(6179, "1500L-liquid-distribution-system", "ftsj2udk4fw"),  //  配液装置A
    PYZZB(6175, "630L-liquid-distribution-system", "6oxdh5r6so5"),  //  配液装置B
    GZJA(6174, "chutian-filling-machine-1", "zxivbtcj7cq"),  //  灌装机A
    XPJB(6172, "AQCL20-5WashingMachine2", "m65nv9sqoca"),  //  洗瓶机B
    SDHXB(6173, "chutian-tunnel-oven2", "zgaad2sfzif"),  //  隧道烘箱B
    GZJB(6174, "chutian-filling-machine-2", "zxivbtcj7cq"),  //  灌装机B
    SDHXC(6173, "dongfulong-tunnel-oven", "deoi88dm2vr"),  //  隧道烘箱C
    MJGA(6176, "sterilization-cabinet-1", "zn9a8yxnx12"),  //  灭菌柜A
    MJGB(6176, "sterilization-cabinet-2", "zn9a8yxnx12"),  //  灭菌柜B
    DJJA(6177, "light1", "y3b16tt5k1s"),  //  灯检机A
    JLJB(6184, "leak_picker", "bi75y1k7ya7"),  //  捡漏机A
    TQJB(6178, " 1200-labeling-machine", "6w2e28fo9es"),  //  贴签机A
    DJJB(6177, "light2", "y3b16tt5k1s"),  //  灯检机B
    TQJA(6178, "labeling-machine", "i5x7hjp7ly2"),  //  贴签机B
    DZBQMA(6185, "electronic-supervision-code", "n1mzw8hkmbl"),  //  电子监管码A
    ZXJA(6187, "water-needle-packing-machine", "x08asug6ucv"),  //  装箱机A
    XPJA(6172, "AQCL20-5WashingMachine1", "m65nv9sqoca"),  //  洗瓶机A
    SBHXA(6173, "oven1", "zgaad2sfzif"),  //  隧道烘箱A
//    XPJC(6172, "", ""),  //  洗瓶机C
//    PYZZC(6175, "", ""),//  配液装置C
//    GZJC(6174, "", ""),  //  灌装机C
    DFLGZJ(6174, "dongfulong", "adsonbmpcsq"),  //  东富龙灌装机
//    PZBJZA(6181, "", ""),  //  泡罩包装机A
//    ZHJA(6186, "", ""),  //  装盒机A
//    KBJA(6182, "", ""),  //  捆包机A
//    JLJA(6184, "", ""),  //  捡漏机B
    TFSMJG(6175, "drying-sterilizing-cabinet", "7tf9m5qr70b"),//通风式干燥灭菌柜
    CSDA(6175, "A-line-speed", "3bn5iutzfz1"),  //  传送带A
    CSDB(6175, "B-line-speed", "7fufoh7ktxn"),//  传送带B
    COUNTER(0, "AA71801000000001", "sa6grsjs0g9"),//  计数器
    ;


    private int modelId;
    private String devName;
    private String productKey;


    DeviceAndTargetEnum(int modelId, String devName, String productKey) {
        this.modelId = modelId;
        this.devName = devName;
        this.productKey = productKey;
    }

    public int getModelId() {
        return modelId;
    }

    public String getDevName() {
        return devName;
    }

    public String getProductKey() {
        return productKey;
    }

    public static String getProductKeyByModelId(Integer modelId) {
        if (modelId == null) {
            return null;
        }
        for (DeviceAndTargetEnum deviceAndTargetEnum : DeviceAndTargetEnum.values()) {
            if (deviceAndTargetEnum.modelId == modelId) {
                return deviceAndTargetEnum.productKey;
            }
        }
        return null;
    }

    public static String getDevNameByModelId(Integer modelId) {
        if (modelId == null) {
            return null;
        }
        for (DeviceAndTargetEnum deviceAndTargetEnum : DeviceAndTargetEnum.values()) {
            if (deviceAndTargetEnum.modelId == modelId) {
                return deviceAndTargetEnum.devName;
            }
        }
        return null;
    }


}
