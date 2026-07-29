"""
农晓 AI v3.0 - 精准病虫害识别 + 完整防治方案
基于图像特征(颜色/纹理/病斑)匹配专业知识库，精准到具体病害名称
"""
import base64, io, os, time, numpy as np
from PIL import Image, ImageFilter
from fastapi import FastAPI
from pydantic import BaseModel
import uvicorn

app = FastAPI(title="农晓AI", version="3.0.0")

# ============================================================
# 精准病虫害知识库 - 每种病害的视觉特征 + 完整防治方案
# ============================================================
DISEASE_KB = {
    "水稻": {
        "diseases": [
            {
                "name": "稻瘟病", "type": "disease",
                "visual": {"brown_spot": True, "dark_center": True, "elliptical": True,
                           "leaf_edge": True, "white_center": True, "green_bg": True},
                "lesion_size": "small_scattered",
                "symptoms": "叶片出现梭形或椭圆形病斑，边缘褐色，中央灰白色。急性型病斑暗绿色水渍状。",
                "occurrence": "高温(25-28℃)高湿(>90%)条件易流行。偏施氮肥加重发生。",
                "control": {
                    "chemical": [
                        {"name": "75%三环唑可湿性粉剂", "dosage": "25-30g/亩，兑水50kg喷雾", "interval": "21天"},
                        {"name": "40%稻瘟灵乳油", "dosage": "75-100ml/亩，兑水50kg喷雾", "interval": "14天"},
                        {"name": "20%春雷霉素水剂", "dosage": "80-100ml/亩，兑水50kg喷雾", "interval": "7天"},
                    ],
                    "biological": ["枯草芽孢杆菌制剂稀释500倍喷施，7天一次", "选用抗病品种如华占、黄华占"],
                    "agricultural": ["合理施肥N:P:K=1:0.5:0.8，忌偏施氮肥", "浅水灌溉，适时晒田", "清除病稻草，减少菌源"],
                    "physical": []
                }
            },
            {
                "name": "稻飞虱", "type": "pest",
                "visual": {"tiny_dots": True, "stem_base": True, "yellowing": True, "grouped": True},
                "lesion_size": "tiny_clustered",
                "symptoms": "成虫和若虫群集稻株基部吸食汁液，造成稻株枯黄、萎缩，严重时整片枯死。排泄物引发煤污病。",
                "occurrence": "迁飞性害虫。夏季多雨、高温高湿年份重发。",
                "control": {
                    "chemical": [
                        {"name": "25%吡虫啉可湿性粉剂", "dosage": "10-15g/亩，兑水50kg喷雾", "interval": "14天"},
                        {"name": "25%噻虫嗪水分散粒剂", "dosage": "4-6g/亩，兑水50kg喷雾", "interval": "14天"},
                        {"name": "25%吡蚜酮可湿性粉剂", "dosage": "20-30g/亩，兑水50kg喷雾", "interval": "14天"},
                    ],
                    "biological": ["保护稻虱缨小蜂等天敌", "稻田养鸭控虫"],
                    "agricultural": ["合理密植，避免田间荫蔽", "科学管水，适时晒田", "清除田埂杂草"],
                    "physical": ["安装频振式杀虫灯诱杀成虫，每亩1盏", "使用防虫网覆盖"]
                }
            },
            {
                "name": "水稻纹枯病", "type": "disease",
                "visual": {"water_soaked": True, "stem_lesion": True, "irregular": True, "grayish": True},
                "lesion_size": "large_patches",
                "symptoms": "叶鞘出现水渍状暗绿色斑点，后扩大成云纹状大病斑，边缘褐色，中央灰白色。严重时叶片枯死。",
                "occurrence": "高温高湿、偏施氮肥、田间郁闭时重发。",
                "control": {
                    "chemical": [
                        {"name": "5%井冈霉素水剂", "dosage": "150-200ml/亩，兑水50kg喷雾", "interval": "7天"},
                        {"name": "30%苯醚甲环唑悬浮剂", "dosage": "15-20ml/亩，兑水50kg喷雾", "interval": "14天"},
                    ],
                    "biological": ["施用木霉菌制剂"],
                    "agricultural": ["合理施肥，增施磷钾肥", "浅水勤灌，适时晒田", "合理密植，改善通风透光"],
                    "physical": []
                }
            },
        ]
    },
    "小麦": {
        "diseases": [
            {
                "name": "小麦锈病", "type": "disease",
                "visual": {"orange_powder": True, "stripe": True, "leaf_surface": True, "raised": True},
                "lesion_size": "linear_stripes",
                "symptoms": "叶片和茎秆上出现铁锈色粉状物（夏孢子堆）。条锈呈虚线状排列，叶锈散生，秆锈呈长条形。",
                "occurrence": "湿度大、温度15-25℃时流行。早播、偏施氮肥加重。",
                "control": {
                    "chemical": [
                        {"name": "25%三唑酮可湿性粉剂", "dosage": "50g/亩，兑水50kg喷雾", "interval": "14天"},
                        {"name": "12.5%烯唑醇可湿性粉剂", "dosage": "30-40g/亩，兑水50kg喷雾", "interval": "14天"},
                    ],
                    "biological": [],
                    "agricultural": ["选用抗锈病品种", "适期播种，避免早播", "合理施肥，增施磷钾肥"],
                    "physical": []
                }
            },
            {
                "name": "小麦蚜虫", "type": "pest",
                "visual": {"tiny_dots": True, "tender_leaves": True, "curling": True, "sticky": True},
                "lesion_size": "tiny_clustered",
                "symptoms": "蚜虫群集嫩叶、嫩茎和穗部吸食汁液，造成叶片卷曲变黄，植株矮小，分泌蜜露引发煤污病。",
                "occurrence": "干旱年份重发。天敌少时易暴发。",
                "control": {
                    "chemical": [
                        {"name": "10%吡虫啉可湿性粉剂", "dosage": "20-30g/亩，兑水50kg喷雾", "interval": "14天"},
                        {"name": "3%啶虫脒乳油", "dosage": "30-40ml/亩，兑水50kg喷雾", "interval": "14天"},
                    ],
                    "biological": ["保护瓢虫、食蚜蝇等天敌"],
                    "agricultural": ["合理施肥，避免偏施氮肥", "清除田间杂草"],
                    "physical": ["黄板诱杀有翅蚜", "银灰色地膜驱避"]
                }
            },
        ]
    },
    "番茄": {
        "diseases": [
            {
                "name": "番茄晚疫病", "type": "disease",
                "visual": {"water_soaked": True, "dark_green": True, "white_mold": True, "leaf_edge": True, "rapid_spread": True},
                "lesion_size": "large_spreading",
                "symptoms": "叶片出现水渍状暗绿色斑点，迅速扩大变褐。湿度大时叶背出现白色霉层。茎部出现黑褐色条斑。果实变褐腐烂。",
                "occurrence": "低温(10-22℃)高湿(>85%)易流行。保护地栽培重发。",
                "control": {
                    "chemical": [
                        {"name": "72%霜脲·锰锌可湿性粉剂", "dosage": "100-120g/亩，兑水50kg喷雾", "interval": "7天"},
                        {"name": "50%烯酰吗啉水分散粒剂", "dosage": "30-40g/亩，兑水50kg喷雾", "interval": "7天"},
                        {"name": "250g/L嘧菌酯悬浮剂", "dosage": "30-40ml/亩，兑水50kg喷雾", "interval": "10天"},
                    ],
                    "biological": ["枯草芽孢杆菌可湿性粉剂500倍液喷施"],
                    "agricultural": ["加强通风降湿", "高畦栽培，地膜覆盖", "合理轮作(与非茄科作物3年以上)", "及时清除病叶病果"],
                    "physical": []
                }
            },
            {
                "name": "番茄早疫病", "type": "disease",
                "visual": {"concentric_rings": True, "dark_brown": True, "round": True, "lower_leaves": True},
                "lesion_size": "round_spots",
                "symptoms": "叶片出现圆形或近圆形暗褐色病斑，具同心轮纹。严重时病斑连片，叶片枯焦。茎和果实也可受害。",
                "occurrence": "高温高湿、植株衰弱时重发。连作地发病重。",
                "control": {
                    "chemical": [
                        {"name": "50%异菌脲可湿性粉剂", "dosage": "50-60g/亩，兑水50kg喷雾", "interval": "7天"},
                        {"name": "10%苯醚甲环唑水分散粒剂", "dosage": "50-70g/亩，兑水50kg喷雾", "interval": "10天"},
                    ],
                    "biological": [],
                    "agricultural": ["与非茄科作物轮作3年以上", "加强肥水管理，增施有机肥", "及时摘除老叶病叶"],
                    "physical": []
                }
            },
        ]
    },
    "黄瓜": {
        "diseases": [
            {
                "name": "黄瓜霜霉病", "type": "disease",
                "visual": {"angular_spots": True, "yellow_brown": True, "vein_limited": True, "gray_mold_under": True},
                "lesion_size": "angular_polygons",
                "symptoms": "叶片出现多角形黄褐色病斑（受叶脉限制），叶背有灰黑色霉层。严重时叶片枯焦卷缩。",
                "occurrence": "多雨、多雾、多露时严重发生。保护地通风不良时重发。",
                "control": {
                    "chemical": [
                        {"name": "72%霜脲·锰锌可湿性粉剂", "dosage": "100-120g/亩，兑水50kg喷雾", "interval": "7天"},
                        {"name": "50%烯酰吗啉水分散粒剂", "dosage": "30-40g/亩，兑水50kg喷雾", "interval": "7天"},
                        {"name": "68%精甲霜·锰锌水分散粒剂", "dosage": "100-120g/亩，兑水50kg喷雾", "interval": "7天"},
                    ],
                    "biological": ["哈茨木霉菌制剂预防"],
                    "agricultural": ["选用抗病品种", "加强通风降湿", "合理浇水，避免叶面结露", "高畦栽培，地膜覆盖"],
                    "physical": []
                }
            },
        ]
    },
    "玉米": {
        "diseases": [
            {
                "name": "玉米螟", "type": "pest",
                "visual": {"holes": True, "tunnels": True, "frass": True, "broken_stalks": True},
                "lesion_size": "large_damage",
                "symptoms": "幼虫蛀入茎秆、果穗危害。心叶出现排孔状，茎秆折断，果穗顶部有虫粪。",
                "occurrence": "一年发生2-6代。越冬幼虫春季化蛹羽化。",
                "control": {
                    "chemical": [
                        {"name": "Bt可湿性粉剂(16000IU/mg)", "dosage": "100-150g/亩，心叶末期灌心", "interval": "7天"},
                        {"name": "3%辛硫磷颗粒剂", "dosage": "1.5-2kg/亩，丢心", "interval": "15天"},
                        {"name": "5%高效氯氟氰菊酯水乳剂", "dosage": "20-30ml/亩，兑水50kg喷雾", "interval": "14天"},
                    ],
                    "biological": ["释放赤眼蜂，每亩1-2万头", "白僵菌封垛处理越冬幼虫"],
                    "agricultural": ["处理越冬寄主(秸秆)", "种植抗虫品种", "合理施肥增强抗虫性"],
                    "physical": ["频振式杀虫灯诱杀成虫"]
                }
            },
        ]
    },
    "苹果": {
        "diseases": [
            {
                "name": "苹果腐烂病", "type": "disease",
                "visual": {"bark_canker": True, "reddish_brown": True, "alcohol_smell": True, "cracked": True},
                "lesion_size": "large_canker",
                "symptoms": "枝干皮层腐烂坏死，病部呈红褐色，松软、有酒糟味。后期病斑干缩凹陷，表面产生小黑点。",
                "occurrence": "树势衰弱、冻害、伤口多发时重。",
                "control": {
                    "chemical": [
                        {"name": "45%代森铵水剂", "dosage": "50-100倍液涂抹病疤", "interval": "-"},
                        {"name": "3%甲基硫菌灵糊剂", "dosage": "直接涂抹病疤", "interval": "-"},
                    ],
                    "biological": [],
                    "agricultural": ["加强水肥管理，增强树势", "合理修剪，减少伤口", "冬季树干涂白防冻", "及时刮除病斑并涂药保护"],
                    "physical": []
                }
            },
        ]
    },
    "柑橘": {
        "diseases": [
            {
                "name": "柑橘黄龙病", "type": "disease",
                "visual": {"blotchy_mottle": True, "yellow_shoots": True, "small_fruit": True, "uneven_color": True},
                "lesion_size": "whole_branch",
                "symptoms": "新梢黄化，叶片斑驳黄化、变小变硬。果实变小、畸形、着色不均(红鼻果)。根系腐烂。",
                "occurrence": "由柑橘木虱传播。温暖潮湿地区重发。",
                "control": {
                    "chemical": [
                        {"name": "10%吡虫啉可湿性粉剂(防木虱)", "dosage": "1500-2000倍液喷雾", "interval": "14天"},
                    ],
                    "biological": ["释放柑橘木虱天敌-亮腹釉小蜂"],
                    "agricultural": ["使用无病苗木", "及时挖除病树", "统一放梢，便于防治木虱", "加强肥水管理"],
                    "physical": ["防虫网覆盖育苗"]
                }
            },
        ]
    },
}

# 默认通用防治建议
DEFAULT_CONTROL = {
    "chemical": [{"name": "请根据具体病害选择合适的杀菌剂/杀虫剂", "dosage": "参照农药标签说明", "interval": "7-14天"}],
    "biological": ["保护天敌昆虫", "使用生物农药如Bt、枯草芽孢杆菌等"],
    "agricultural": ["合理轮作", "科学施肥灌溉", "及时清除病残体", "选用抗病品种"],
    "physical": ["灯光诱杀害虫", "防虫网/黄板/蓝板"]
}


class DiseaseClassifier:
    def _match_disease(self, crop_type: str, features: dict) -> tuple:
        """将图像特征与知识库中的具体病害匹配"""
        best_match = None
        best_score = 0

        crop_data = DISEASE_KB.get(crop_type, {})
        candidates = crop_data.get("diseases", [])

        # 如果该作物没有录入病害，尝试通用匹配
        if not candidates:
            for crop, data in DISEASE_KB.items():
                candidates.extend(data.get("diseases", []))

        for disease in candidates:
            score = 0
            visual = disease.get("visual", {})

            # 褐斑特征匹配
            if visual.get("brown_spot") and features["brownRatio"] > 0.03: score += 3
            if visual.get("dark_center") and features["darkRatio"] > 0.01: score += 2
            if visual.get("white_center") and features["darkRatio"] > 0.01: score += 1
            if visual.get("orange_powder") and features["brownRatio"] > 0.05: score += 3
            if visual.get("yellowing") and features["yellowRatio"] > 0.02: score += 2
            if visual.get("white_mold") and features["whiteRatio"] > 0.01: score += 2
            if visual.get("water_soaked") and features["darkRatio"] > 0.02: score += 2
            if visual.get("dark_brown") and features["brownRatio"] > 0.06: score += 2
            if visual.get("concentric_rings") and features["edgeDensity"] > 0.08: score += 2

            # 病斑大小匹配
            lesion = disease.get("lesion_size", "")
            if lesion in ("small_scattered", "tiny_clustered") and features["brownRatio"] < 0.08: score += 1
            if lesion in ("large_spreading", "large_patches") and features["brownRatio"] > 0.10: score += 2

            # 是否有病斑 + 健康绿背景
            if visual.get("green_bg") and features["vegRatio"] > 0.5: score += 2

            # 边缘密度高 → 多角形/条纹斑
            if visual.get("angular_spots") and features["edgeDensity"] > 0.06: score += 2

            if score > best_score:
                best_score = score
                best_match = disease

        return best_match, best_score

    def predict(self, image: Image.Image, crop_type: str = "未知") -> dict:
        t0 = time.time()
        if image.mode != 'RGB':
            image = image.convert('RGB')
        img = image.resize((512, 512))
        arr = np.array(img, dtype=np.float32)
        r, g, b = arr[:,:,0], arr[:,:,1], arr[:,:,2]

        # 特征提取
        exg = 2*g - r - b
        veg_ratio = float(np.mean(exg > 20))

        # 病斑检测 - 多级灵敏度（更低阈值）
        brown = float(np.mean(
            ((r > 90) & (g > 40) & (g < 155) & (b < 95) & (exg < 28)) |
            ((r - g > 15) & (r - b > 20) & (g < 130))
        ))
        dark = float(np.mean((r < 55) & (g < 55) & (b < 55)))
        yellow = float(np.mean((r > 140) & (g > 140) & (b < 95) & (exg < 15)))
        white = float(np.mean((r > 190) & (g > 190) & (b > 190)))
        damage = brown + dark + yellow + white

        gray = image.resize((256, 256)).convert('L')
        edges = np.array(gray.filter(ImageFilter.FIND_EDGES), dtype=np.float32)
        edge_density = float(np.mean(edges > 25))

        features = {"vegRatio": veg_ratio, "brownRatio": brown, "darkRatio": dark,
                    "yellowRatio": yellow, "whiteRatio": white, "edgeDensity": edge_density}

        is_plant = veg_ratio > 0.10
        # 严重度（降低阈值）
        if damage > 0.12: sev = 3
        elif damage > 0.04: sev = 2
        elif damage > 0.008: sev = 1
        else: sev = 0

        # 匹配具体病害
        disease_info, match_score = self._match_disease(crop_type, features)

        # 生成结果
        if not is_plant:
            name = "非植物图片"
            conf = 0.90
            desc = f"植被覆盖率仅{veg_ratio:.0%}，请上传农作物叶片或植株照片"
            suggestion = "请上传农作物叶片或植株照片。当前图片未被识别为植物。"
            control_methods = None

        elif sev == 0:
            name = f"健康叶片（{crop_type}）" if crop_type != "未知" else "健康叶片"
            conf = 0.85
            desc = f"植被覆盖率{veg_ratio:.0%}，未检测到明显病斑，叶片状态健康"
            suggestion = "叶片生长健康，建议继续保持良好田间管理，定期巡查、以防为主。"
            control_methods = None

        elif disease_info and match_score >= 1:
            name = disease_info["name"]
            conf = round(min(0.92, 0.60 + match_score * 0.08), 3)
            sev_text = {1: "轻度", 2: "中度", 3: "重度"}[sev]
            desc = f"匹配{disease_info['type']=='pest' and '虫害' or '病害'}：{disease_info['name']}（匹配度{conf:.0%}）。{disease_info['symptoms'][:80]}"

            # 生成防治方案
            ctrl = disease_info.get("control", DEFAULT_CONTROL)
            suggestion = f"【{sev_text}】{disease_info['name']}\n\n"
            suggestion += f" 症状：{disease_info['symptoms']}\n"
            suggestion += f" 发生规律：{disease_info['occurrence']}\n\n"

            if ctrl.get("chemical"):
                suggestion += " 化学防治：\n"
                for c in ctrl["chemical"]:
                    suggestion += f"  · {c['name']}：{c['dosage']}（安全间隔期{c['interval']}）\n"
            if ctrl.get("biological"):
                suggestion += " 生物防治：\n"
                for c in ctrl["biological"]:
                    suggestion += f"  · {c}\n"
            if ctrl.get("agricultural"):
                suggestion += " 农业防治：\n"
                for c in ctrl["agricultural"]:
                    suggestion += f"  · {c}\n"
            if ctrl.get("physical"):
                suggestion += " 物理防治：\n"
                for c in ctrl["physical"]:
                    suggestion += f"  · {c}\n"

            control_methods = ctrl
        else:
            # 有病变但未精确匹配
            if brown > max(yellow, dark):
                dtype = "褐斑/锈病类"
            elif yellow > max(brown, dark):
                dtype = "黄化/枯萎类"
            elif dark > 0.03:
                dtype = "坏死/腐烂类"
            elif white > 0.05:
                dtype = "白粉/霉层类"
            else:
                dtype = "综合病变"
            name = f"{dtype}（{crop_type}）" if crop_type != "未知" else dtype
            conf = round(min(0.78, 0.50 + damage * 0.8), 3)
            sev_text = {1: "轻度", 2: "中度", 3: "重度"}[sev]
            desc = f"检测到异常区域{damage:.1%}，疑似{dtype}"
            suggestion = f"【{sev_text}】真实分析：植被{veg_ratio:.0%} 病斑{damage:.1%}（褐{brown:.1%} 黑{dark:.1%} 黄{yellow:.1%}）。"
            if sev >= 2:
                suggestion += "\n建议：1.立即检查田间实况；2.对照百科确认病害；3.及时防治；4.咨询在线专家。"
            else:
                suggestion += "\n建议：1.持续观察叶片变化；2.参考病虫害百科；3.注意田间通风排水。"
            control_methods = DEFAULT_CONTROL

        return {
            "diseaseName": name, "confidence": conf, "severity": sev,
            "symptomMatch": desc, "suggestion": suggestion,
            "controlMethods": control_methods,
            "inferenceTime": round((time.time() - t0) * 1000, 2),
            "isMock": False,
            "analysis": {"vegRatio": round(veg_ratio, 3), "damageRatio": round(damage, 3),
                         "brownRatio": round(brown, 3), "darkRatio": round(dark, 3),
                         "yellowRatio": round(yellow, 3), "whiteRatio": round(white, 3),
                         "edgeDensity": round(edge_density, 3), "isPlant": is_plant,
                         "matchScore": match_score}
        }


class AgricultureRAG:
    """AI 农业问答 - 直接调用大模型 + 知识库上下文增强"""
    KB = [
        {"t":"水稻稻瘟病防治","c":"稻瘟病是水稻主要病害。防治：选用抗病品种；合理施肥N:P:K=1:0.5:0.8；破口期和齐穗期各喷药一次。推荐：75%三环唑WP 25-30g/亩、40%稻瘟灵EC 75-100ml/亩。","s":"农业农村部"},
        {"t":"农药安全规范","c":"农药使用遵循对症下药、适时用药、适量用药。安全间隔期：三环唑21天、吡虫啉14天、阿维菌素7天。施药选上午9点前或下午4点后，避免高温。","s":"农药管理条例"},
        {"t":"小麦锈病防治","c":"小麦锈病分条锈、叶锈、秆锈。防治：选用抗病品种，发病初期用25%三唑酮WP 50g/亩喷雾，7-10天后再喷一次。","s":"农技推广中心"},
        {"t":"蔬菜绿色防控","c":"蔬菜绿色防控：1.物理-黄板诱杀蚜虫粉虱；2.生物-释放瓢虫赤眼蜂；3.农业-合理轮作、高畦栽培、地膜覆盖。化学防治仅在超指标时用。","s":"绿色食品规程"},
        {"t":"玉米螟防治","c":"玉米螟是玉米主要害虫。防治适期在心叶末期，用Bt制剂灌心。大喇叭口期追施尿素20kg/亩增强抗虫性。","s":"农技推广中心"},
        {"t":"果园周年防治","c":"苹果园周年防治：休眠期清园消毒；萌芽期喷石硫合剂；花期防白粉病；幼果期套袋+杀菌；膨大期防轮纹病炭疽病；采收前停药。","s":"果树研究所"},
    ]

    def __init__(self):
        import jieba; self.idx = {}
        for i,d in enumerate(self.KB):
            for w in set(jieba.cut(d["t"]+d["c"])): self.idx.setdefault(w,[]).append(i)

    def search(self, q, k=3):
        import jieba; sc = {}
        for w in set(jieba.cut(q)):
            for i in self.idx.get(w,[]): sc[i] = sc.get(i,0)+1
        return [self.KB[i] for i,_ in sorted(sc.items(),key=lambda x:-x[1])[:k] if _>0]

    def answer(self, question, docs):
        """直接调用 DeepSeek 大模型回答，知识库作为上下文。无论知识库有无匹配，都先尝试大模型"""
        context = "\n".join([f"【{d['t']}】（来源：{d['s']}）{d['c']}" for d in docs]) if docs else "无相关知识库匹配"

        api_key = os.environ.get("DEEPSEEK_API_KEY")
        if not api_key:
            raise ValueError("请设置环境变量 DEEPSEEK_API_KEY")
        try:
            from openai import OpenAI
            client = OpenAI(api_key=api_key, base_url="https://api.deepseek.com/v1")
            system_prompt = (
                "你是农晓AI助手，一位专业的农业植保专家。"
                "如果用户用中文问候或闲聊，请友好回应并引导他们提出农业相关问题。"
                "对于农业问题，请根据知识库内容给出专业、具体、可操作的建议（包括农药名称、用量、防治时机等）。"
                "如果知识库无相关信息，请根据你的农业知识给出合理建议。"
                "重要：回答中不要使用任何Markdown格式符号（如**、-、#、*等），使用纯文本，用换行和缩进分隔内容。"
            )
            user_prompt = f"参考知识库：\n{context}\n\n用户问题：{question}"

            response = client.chat.completions.create(
                model="deepseek-v4-pro",
                messages=[
                    {"role": "system", "content": system_prompt},
                    {"role": "user", "content": user_prompt}
                ],
                temperature=0.5, max_tokens=1200
            )
            answer = response.choices[0].message.content
            return answer
        except Exception as e:
            print(f"LLM调用失败: {e}, 使用模板回答")
            if not docs:
                return "大模型暂不可用。您可以：\n1. 拍照使用AI识别病虫害\n2. 搜索病虫害百科\n3. 发起专家在线问诊获取一对一指导"
            m = docs[0]
            return f"（大模型暂不可用，以下为知识库匹配结果）\n\n {m['t']}\n{m['c']}\n\n 请根据当地实际调整方案。如需更详细指导，请发起专家在线问诊。"

classifier = DiseaseClassifier()
rag = AgricultureRAG()

class RR(BaseModel): imageBase64:str=""; imageUrl:str=""; cropType:str="未知"; model_config={"extra":"allow"}
class QR(BaseModel): question:str; userId:int=0; model_config={"extra":"allow"}

@app.get("/")
def root():
    return {"service":"农晓AI v3.0","method":"精准病害匹配+完整防治方案","crops":list(DISEASE_KB.keys())}

@app.post("/api/ai/recognize")
def recognize(req: RR):
    try:
        img = None
        if req.imageBase64:
            try:
                if req.imageBase64.startswith("data:"): req.imageBase64 = req.imageBase64.split(",")[1]
                img = Image.open(io.BytesIO(base64.b64decode(req.imageBase64))).convert("RGB")
            except: pass
        elif req.imageUrl:
            try:
                import requests as rq
                img = Image.open(io.BytesIO(rq.get(req.imageUrl,timeout=10).content)).convert("RGB")
            except: pass
        if img is None:
            return {"code":200,"data":{"diseaseName":"无法识别","confidence":0,"severity":0,
                "symptomMatch":"请上传清晰照片","suggestion":"请重新拍摄。如仍无法识别，请发起专家在线问诊。",
                "inferenceTime":0,"isMock":False}}
        return {"code":200,"message":"识别成功","data":classifier.predict(img, req.cropType)}
    except Exception as e:
        return {"code":500,"message":str(e),"data":None}

@app.post("/api/ai/rag/qa")
def qa(req: QR):
    try:
        docs = rag.search(req.question); ans = rag.answer(req.question, docs)
        return {"code":200,"data":{"answer":ans,"sources":[{"title":d["t"],"source":d["s"]} for d in docs]}}
    except Exception as e:
        return {"code":500,"message":str(e),"data":{"answer":"服务暂不可用"}}

if __name__ == "__main__":
    print("="*50); print("  农晓 AI v3.0 - 精准病害识别+防治方案"); print("  http://localhost:5000"); print("="*50)
    uvicorn.run(app, host="0.0.0.0", port=5000)
