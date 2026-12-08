package com.pratamax.pxclone.core.storage

import androidx.compose.runtime.Immutable
import kotlin.random.Random

@Immutable
data class DeviceModelSpec(
    val brand: String,
    val brandKey: String,
    val manufacturer: String,
    val modelName: String,
    val modelCode: String
) {
    val fullModel: String get() = "$modelName ($modelCode)"
    val fullBrand: String get() = "$brandKey ($manufacturer)"
}

object DevicePresetCatalog {

    val allModels: List<DeviceModelSpec> = listOf(
        // Samsung
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S25 Ultra", "SM-S938B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S25+", "SM-S936B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S25", "SM-S931B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S24 Ultra", "SM-S928B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S24+", "SM-S926B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S24", "SM-S921B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S24 FE", "SM-S721B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S23 Ultra", "SM-S918B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy S23", "SM-S911B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy Z Fold6", "SM-F956B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy Z Flip6", "SM-F741B"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy A55 5G", "SM-A556E"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy A35 5G", "SM-A356E"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy A15 5G", "SM-A156E"),
        DeviceModelSpec("Samsung", "SAMSUNG", "Samsung", "Galaxy M55 5G", "SM-M556B"),

        // Google
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 9 Pro XL", "GGX8B"),
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 9 Pro", "GEC77"),
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 9", "G2YBB"),
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 9 Pro Fold", "GGH2X"),
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 8 Pro", "GC3VE"),
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 8", "GKWS6"),
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 8a", "GKV4X"),
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 7 Pro", "GP4BC"),
        DeviceModelSpec("Google", "GOOGLE", "Google", "Pixel 7a", "GWKK3"),

        // Xiaomi
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 15 Ultra", "25010PN30G"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 15 Pro", "24101PNB7C"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 15", "24129PN74G"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 14 Ultra", "24030PN60G"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 14 Pro", "23116PN5BC"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 14", "23127PN0CG"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 14T Pro", "2407FPN8EG"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 14T", "2406APNFAG"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 13 Ultra", "2304FPN6DG"),
        DeviceModelSpec("Xiaomi", "XIAOMI", "Xiaomi", "Xiaomi 13T Pro", "23078PND5G"),

        // POCO
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO F7 Ultra", "24122RKC7G"),
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO F6 Pro", "23113RKC6G"),
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO F6", "24069PC21G"),
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO X7 Pro", "2412DPC0AG"),
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO X6 Pro", "2311DRK48G"),
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO X6 5G", "23122PCD1G"),
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO M6 Pro", "2312FPCA6G"),
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO F5 Pro", "23013PC75G"),
        DeviceModelSpec("POCO", "POCO", "Xiaomi", "POCO F5", "23049PCD8G"),

        // Redmi
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi Note 14 Pro+", "24115RA8EG"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi Note 14 Pro", "24090RA29G"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi Note 14", "24117RN76G"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi Note 13 Pro+", "23090RA98G"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi Note 13 Pro", "2312DRA50G"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi Note 13", "23129RAA4G"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi K80 Pro", "24122RKC7C"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi K70 Pro", "23117RK66C"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi Turbo 3", "24069RA21C"),
        DeviceModelSpec("Redmi", "REDMI", "Xiaomi", "Redmi 14C", "2409BRN2CG"),

        // OPPO
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "Find X8 Pro", "CPH2659"),
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "Find X8", "CPH2651"),
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "Find X7 Ultra", "PHY110"),
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "Find N3", "CPH2499"),
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "Reno13 Pro 5G", "CPH2697"),
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "Reno12 Pro 5G", "CPH2629"),
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "Reno12 5G", "CPH2625"),
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "Reno11 Pro 5G", "CPH2607"),
        DeviceModelSpec("OPPO", "OPPO", "OPPO", "OPPO A3 Pro 5G", "CPH2665"),

        // Vivo
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo X200 Pro", "V2413"),
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo X200", "V2415"),
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo X100 Ultra", "V2366GA"),
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo X100 Pro", "V2324A"),
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo X100", "V2308"),
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo V40 Pro", "V2347"),
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo V40 5G", "V2348"),
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo V30 Pro", "V2319"),
        DeviceModelSpec("Vivo", "VIVO", "vivo", "Vivo Y28", "V2352"),

        // iQOO
        DeviceModelSpec("iQOO", "IQOO", "vivo", "iQOO 13", "I2401"),
        DeviceModelSpec("iQOO", "IQOO", "vivo", "iQOO 12", "V2307A"),
        DeviceModelSpec("iQOO", "IQOO", "vivo", "iQOO 11", "I2212"),
        DeviceModelSpec("iQOO", "IQOO", "vivo", "iQOO Neo9 Pro", "I2304"),
        DeviceModelSpec("iQOO", "IQOO", "vivo", "iQOO Z9 Turbo", "V2352A"),
        DeviceModelSpec("iQOO", "IQOO", "vivo", "iQOO Z9x 5G", "I2219"),

        // OnePlus
        DeviceModelSpec("OnePlus", "ONEPLUS", "OnePlus", "OnePlus 13", "CPH2653"),
        DeviceModelSpec("OnePlus", "ONEPLUS", "OnePlus", "OnePlus 13R", "CPH2645"),
        DeviceModelSpec("OnePlus", "ONEPLUS", "OnePlus", "OnePlus 12", "CPH2581"),
        DeviceModelSpec("OnePlus", "ONEPLUS", "OnePlus", "OnePlus 12R", "CPH2609"),
        DeviceModelSpec("OnePlus", "ONEPLUS", "OnePlus", "OnePlus Open", "CPH2551"),
        DeviceModelSpec("OnePlus", "ONEPLUS", "OnePlus", "OnePlus 11", "CPH2449"),
        DeviceModelSpec("OnePlus", "ONEPLUS", "OnePlus", "OnePlus Nord 4", "CPH2663"),
        DeviceModelSpec("OnePlus", "ONEPLUS", "OnePlus", "OnePlus Nord CE4", "CPH2613"),

        // Realme
        DeviceModelSpec("Realme", "REALME", "realme", "Realme GT 7 Pro", "RMX5011"),
        DeviceModelSpec("Realme", "REALME", "realme", "Realme GT 6", "RMX3851"),
        DeviceModelSpec("Realme", "REALME", "realme", "Realme GT 6T", "RMX3853"),
        DeviceModelSpec("Realme", "REALME", "realme", "Realme 13 Pro+", "RMX3921"),
        DeviceModelSpec("Realme", "REALME", "realme", "Realme 12 Pro+", "RMX3840"),
        DeviceModelSpec("Realme", "REALME", "realme", "Realme Narzo 70 Pro", "RMX3868"),
        DeviceModelSpec("Realme", "REALME", "realme", "Realme C67", "RMX3890"),

        // ASUS
        DeviceModelSpec("ASUS", "ASUS", "Asus", "ROG Phone 9 Pro", "AI2501"),
        DeviceModelSpec("ASUS", "ASUS", "Asus", "ROG Phone 8 Pro", "AI2401"),
        DeviceModelSpec("ASUS", "ASUS", "Asus", "ROG Phone 8", "AI2401_A"),
        DeviceModelSpec("ASUS", "ASUS", "Asus", "ROG Phone 7", "AI2205"),
        DeviceModelSpec("ASUS", "ASUS", "Asus", "Zenfone 11 Ultra", "AI2401_H"),
        DeviceModelSpec("ASUS", "ASUS", "Asus", "Zenfone 10", "AI2302"),

        // Nothing
        DeviceModelSpec("Nothing", "NOTHING", "Nothing", "Nothing Phone (2)", "A065"),
        DeviceModelSpec("Nothing", "NOTHING", "Nothing", "Nothing Phone (2a) Plus", "A142P"),
        DeviceModelSpec("Nothing", "NOTHING", "Nothing", "Nothing Phone (2a)", "A142"),
        DeviceModelSpec("Nothing", "NOTHING", "Nothing", "CMF Phone 1", "A015"),

        // Infinix
        DeviceModelSpec("Infinix", "INFINIX", "Infinix", "Infinix GT 20 Pro", "X6871"),
        DeviceModelSpec("Infinix", "INFINIX", "Infinix", "Infinix Zero 40 5G", "X6861"),
        DeviceModelSpec("Infinix", "INFINIX", "Infinix", "Infinix Note 40 Pro+", "X6851B"),
        DeviceModelSpec("Infinix", "INFINIX", "Infinix", "Infinix Note 40", "X6853"),
        DeviceModelSpec("Infinix", "INFINIX", "Infinix", "Infinix Hot 50 Pro+", "X6880"),

        // Tecno
        DeviceModelSpec("Tecno", "TECNO", "TECNO", "Phantom V Fold2", "AE10"),
        DeviceModelSpec("Tecno", "TECNO", "TECNO", "Camon 30 Premier", "CL9"),
        DeviceModelSpec("Tecno", "TECNO", "TECNO", "Camon 30 Pro 5G", "CL8"),
        DeviceModelSpec("Tecno", "TECNO", "TECNO", "Pova 6 Pro 5G", "LI9"),
        DeviceModelSpec("Tecno", "TECNO", "TECNO", "Spark 30 Pro", "KL7"),

        // Motorola
        DeviceModelSpec("Motorola", "MOTOROLA", "motorola", "Edge 50 Ultra", "XT2401-1"),
        DeviceModelSpec("Motorola", "MOTOROLA", "motorola", "Edge 50 Pro", "XT2403-2"),
        DeviceModelSpec("Motorola", "MOTOROLA", "motorola", "Razr 50 Ultra", "XT2451-3"),
        DeviceModelSpec("Motorola", "MOTOROLA", "motorola", "Moto G85 5G", "XT2427-2"),

        // Sony
        DeviceModelSpec("Sony", "SONY", "Sony", "Xperia 1 VI", "XQ-EC72"),
        DeviceModelSpec("Sony", "SONY", "Sony", "Xperia 1 V", "XQ-DQ72"),
        DeviceModelSpec("Sony", "SONY", "Sony", "Xperia 5 V", "XQ-DE72"),
        DeviceModelSpec("Sony", "SONY", "Sony", "Xperia 10 VI", "XQ-ES72"),

        // Honor
        DeviceModelSpec("Honor", "HONOR", "HONOR", "Magic7 Pro", "PTP-N49"),
        DeviceModelSpec("Honor", "HONOR", "HONOR", "Magic6 Pro", "BVL-N49"),
        DeviceModelSpec("Honor", "HONOR", "HONOR", "Magic V3", "FCP-N49"),
        DeviceModelSpec("Honor", "HONOR", "HONOR", "Honor 200 Pro", "ELP-NX9"),
        DeviceModelSpec("Honor", "HONOR", "HONOR", "Honor X9b", "ALI-NX1"),

        // Huawei
        DeviceModelSpec("Huawei", "HUAWEI", "HUAWEI", "Pura 70 Ultra", "HBP-LX9"),
        DeviceModelSpec("Huawei", "HUAWEI", "HUAWEI", "Pura 70 Pro", "HBN-LX9"),
        DeviceModelSpec("Huawei", "HUAWEI", "HUAWEI", "Mate 60 Pro", "ALN-AL00"),
        DeviceModelSpec("Huawei", "HUAWEI", "HUAWEI", "Nova 12s", "FOA-LX9")
    )

    val brands: List<String> by lazy {
        allModels.map { it.brand }.distinct()
    }

    fun modelsForBrand(brand: String?): List<DeviceModelSpec> {
        if (brand.isNullOrBlank()) return allModels
        return allModels.filter { it.brand.equals(brand, ignoreCase = true) }
    }

    fun search(query: String, brand: String? = null): List<DeviceModelSpec> {
        val base = modelsForBrand(brand)
        val q = query.trim().lowercase()
        if (q.isEmpty()) return base
        return base.filter {
            it.modelName.lowercase().contains(q) ||
                it.modelCode.lowercase().contains(q) ||
                it.brand.lowercase().contains(q)
        }
    }

    fun randomModel(): DeviceModelSpec = allModels[Random.nextInt(allModels.size)]
}
