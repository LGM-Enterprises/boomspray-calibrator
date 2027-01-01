package io.github.lgm_enterprises.boomspray.domain.model

/**
 * The makes and models named in GRDC's Standard Nozzle Selection Guide (Oct 2024) and Back Pocket Guide (2025),
 * under the type GRDC gives them. Twin jets are listed as such, apart from those GRDC calls high-pressure.
 * Three pre-orifice models have a pressure range of their own in the pocket guide. The rest use their type's.
 * The name is stored in saved jobs, so don't rename an entry.
 */
enum class NozzleModel(
    val make: String,
    val model: String,
    val type: NozzleType,
    val range: PressureRange = type.range,
) {
    TEEJET_XR("TeeJet", "XR", NozzleType.FLAT_FAN),
    HARDI_F("Hardi", "F", NozzleType.FLAT_FAN),
    ARAG_CFLD_C("ARAG", "CFLD-C", NozzleType.PRE_ORIFICE),
    ARAG_CFLD_XC("ARAG", "CFLD-XC", NozzleType.PRE_ORIFICE),
    HARDI_LD("Hardi", "LD", NozzleType.PRE_ORIFICE, PressureRange(1.5, 2.0, 5.0, 5.0)),
    LECHLER_AD("Lechler", "AD", NozzleType.PRE_ORIFICE),
    TEEJET_DG("TeeJet", "DG", NozzleType.PRE_ORIFICE, PressureRange(2.0, 2.0, 4.0, 4.0)),
    TEEJET_TT("TeeJet", "TT", NozzleType.PRE_ORIFICE, PressureRange(1.0, 2.0, 6.0, 6.0)),
    AGROTOP_AIRMIX("agrotop", "AirMix", NozzleType.LOW_PRESSURE_AI),
    ARAG_AFC("ARAG", "AFC", NozzleType.LOW_PRESSURE_AI),
    ARAG_CFA("ARAG", "CFA", NozzleType.LOW_PRESSURE_AI),
    ARAG_CFA_T("ARAG", "CFA-T", NozzleType.LOW_PRESSURE_AI),
    ARAG_CFA_ULTRA("ARAG", "CFA-ULTRA", NozzleType.LOW_PRESSURE_AI),
    HARDI_MINIDRIFT("Hardi", "Minidrift", NozzleType.LOW_PRESSURE_AI),
    HARDI_NANODRIFT("Hardi", "Nanodrift", NozzleType.LOW_PRESSURE_AI),
    DEERE_LDA("John Deere", "Low Drift Air", NozzleType.LOW_PRESSURE_AI),
    DEERE_LDM("John Deere", "Low Drift Max (LDM)", NozzleType.LOW_PRESSURE_AI),
    DEERE_ULD("John Deere", "ULD", NozzleType.LOW_PRESSURE_AI),
    DEERE_ULD_MAX("John Deere", "ULD-Max", NozzleType.LOW_PRESSURE_AI),
    LECHLER_IDK("Lechler", "IDK", NozzleType.LOW_PRESSURE_AI),
    TEEJET_AIXR("TeeJet", "AIXR", NozzleType.LOW_PRESSURE_AI),
    HARDI_INJET("Hardi", "Injet", NozzleType.HIGH_PRESSURE_AI),
    LECHLER_ID3("Lechler", "ID3", NozzleType.HIGH_PRESSURE_AI),
    LECHLER_IDTA("Lechler", "IDTA (twin)", NozzleType.HIGH_PRESSURE_AI),
    TEEJET_AI("TeeJet", "AI", NozzleType.HIGH_PRESSURE_AI),
    TEEJET_TTI60("TeeJet", "TTI60 (twin)", NozzleType.HIGH_PRESSURE_AI),
    TEEJET_TTI("TeeJet", "TTI", NozzleType.TURBO_INDUCTION),
    HARDI_MINIDRIFT_DUO("Hardi", "Minidrift Duo", NozzleType.TWIN_JET),
    DEERE_GUARDIAN_AIR_TWIN("John Deere", "Guardian Air Twin", NozzleType.TWIN_JET),
    LECHLER_IDKT("Lechler", "IDKT", NozzleType.TWIN_JET),
    TEEJET_AI3070("TeeJet", "AI3070", NozzleType.TWIN_JET),
    TEEJET_AITTJ60("TeeJet", "AITTJ60", NozzleType.TWIN_JET),
    TEEJET_TTJ60("TeeJet", "TTJ60", NozzleType.TWIN_JET),
    ;

    val label: String get() = "$make $model"

    companion object {
        fun fromName(name: String?): NozzleModel? = entries.firstOrNull { it.name == name }

        fun ofType(type: NozzleType): List<NozzleModel> = entries.filter { it.type == type }
    }
}
