package com.example.data.catalog

import com.example.data.model.CountryCatalog
import com.example.data.model.LeagueDivisionTemplate
import com.example.data.model.RivalClubTemplate
import com.example.data.model.SponsorOffer

object WorldLeaguesCatalog {

    val clubColorPalette: List<Pair<String, Long>> = listOf(
        "Esmeralda" to 0xFF10E878L,
        "Carmesí" to 0xFFDC2626L,
        "Azul Real" to 0xFF2563EBL,
        "Dorado" to 0xFFEAB308L,
        "Violeta" to 0xFF7C3AEDL,
        "Naranja" to 0xFFF97316L,
        "Celeste" to 0xFF0EA5E9L,
        "Obsidiana" to 0xFF1E293BL,
        "Blanco Puro" to 0xFFF8FAFCL,
        "Burdeos" to 0xFF9F1239L
    )

    val formations: List<String> = listOf("4-3-3", "4-4-2", "3-5-2", "4-2-3-1", "5-3-2")

    val sponsors: List<SponsorOffer> = listOf(
        SponsorOffer("Café Local", 55_000, 3, "Apoyo cercano de tu ciudad"),
        SponsorOffer("Energía Verde", 85_000, 3, "Patrocinio estable en divisiones de ascenso"),
        SponsorOffer("Banco Atlántico", 145_000, 2, "Inversión sólida para pelear arriba"),
        SponsorOffer("AeroMundo", 230_000, 2, "Proyección nacional e internacional"),
        SponsorOffer("NovaTech Global", 360_000, 1, "Socio principal de élite"),
        SponsorOffer("Horizonte Prime", 480_000, 1, "Contrato premium de máxima categoría")
    )

    val countries: List<CountryCatalog> = listOf(
        CountryCatalog(
            id = "es",
            name = "España",
            flagEmoji = "🇪🇸",
            divisions = listOf(
                LeagueDivisionTemplate(
                    id = "es_1",
                    countryId = "es",
                    name = "Primera División (LaLiga)",
                    tier = 1,
                    avgOverall = 81,
                    baseBudget = 24_000_000,
                    promotionSpots = 1,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("es1_mad", "Real Madrid", "RMA", 87, 0xFFF8FAFC, 0xFFEAB308),
                        rival("es1_bar", "FC Barcelona", "FCB", 86, 0xFF1D4ED8, 0xFFDC2626),
                        rival("es1_atm", "Atlético Madrid", "ATM", 84, 0xFFDC2626, 0xFFF8FAFC),
                        rival("es1_ath", "Athletic Club", "ATH", 81, 0xFFB91C1C, 0xFFF8FAFC),
                        rival("es1_rso", "Real Sociedad", "RSO", 80, 0xFF2563EB, 0xFFF8FAFC),
                        rival("es1_bet", "Real Betis", "BET", 79, 0xFF16A34A, 0xFFF8FAFC),
                        rival("es1_vil", "Villarreal CF", "VIL", 79, 0xFFFACC15, 0xFF1E3A8A),
                        rival("es1_sev", "Sevilla FC", "SEV", 77, 0xFFF8FAFC, 0xFFDC2626),
                        rival("es1_val", "Valencia CF", "VAL", 76, 0xFFF8FAFC, 0xFF1E293B)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "es_2",
                    countryId = "es",
                    name = "Segunda División",
                    tier = 2,
                    avgOverall = 71,
                    baseBudget = 5_500_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("es2_alm", "UD Almería", "ALM", 74, 0xFFDC2626, 0xFFF8FAFC),
                        rival("es2_gra", "Granada CF", "GRA", 73, 0xFFB91C1C, 0xFFF8FAFC),
                        rival("es2_lev", "Levante UD", "LEV", 73, 0xFF1D4ED8, 0xFF9F1239),
                        rival("es2_zar", "Real Zaragoza", "ZAR", 72, 0xFF2563EB, 0xFFF8FAFC),
                        rival("es2_ovi", "Real Oviedo", "OVI", 71, 0xFF1D4ED8, 0xFFEAB308),
                        rival("es2_spo", "Sporting Gijón", "SPO", 71, 0xFFDC2626, 0xFFF8FAFC),
                        rival("es2_cad", "Cádiz CF", "CAD", 70, 0xFFFACC15, 0xFF1D4ED8),
                        rival("es2_dep", "Deportivo Coruña", "DEP", 69, 0xFF2563EB, 0xFFF8FAFC),
                        rival("es2_mal", "Málaga CF", "MAL", 69, 0xFF0EA5E9, 0xFFF8FAFC)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "es_3",
                    countryId = "es",
                    name = "Primera Federación (3ª)",
                    tier = 3,
                    avgOverall = 63,
                    baseBudget = 1_400_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("es3_mur", "Real Murcia", "MUR", 66, 0xFF9F1239, 0xFFF8FAFC),
                        rival("es3_her", "Hércules CF", "HER", 65, 0xFF2563EB, 0xFFF8FAFC),
                        rival("es3_rec", "Recreativo Huelva", "REC", 64, 0xFF1D4ED8, 0xFFF8FAFC),
                        rival("es3_pon", "SD Ponferradina", "PON", 64, 0xFF2563EB, 0xFFFACC15),
                        rival("es3_cul", "Cultural Leonesa", "CUL", 63, 0xFFF8FAFC, 0xFF9F1239),
                        rival("es3_gim", "Nàstic Tarragona", "NAS", 63, 0xFFDC2626, 0xFFF8FAFC),
                        rival("es3_ibi", "UD Ibiza", "IBI", 62, 0xFF0EA5E9, 0xFFF8FAFC),
                        rival("es3_lug", "CD Lugo", "LUG", 61, 0xFFDC2626, 0xFFF8FAFC),
                        rival("es3_alc", "AD Alcorcón", "ALC", 61, 0xFFEAB308, 0xFF1E293B)
                    )
                )
            )
        ),
        CountryCatalog(
            id = "en",
            name = "Inglaterra",
            flagEmoji = "🏴󠁧󠁢󠁥󠁮󠁧󠁿",
            divisions = listOf(
                LeagueDivisionTemplate(
                    id = "en_1",
                    countryId = "en",
                    name = "Premier League",
                    tier = 1,
                    avgOverall = 82,
                    baseBudget = 32_000_000,
                    promotionSpots = 1,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("en1_mci", "Manchester City", "MCI", 87, 0xFF38BDF8, 0xFFF8FAFC),
                        rival("en1_ars", "Arsenal FC", "ARS", 86, 0xFFDC2626, 0xFFF8FAFC),
                        rival("en1_liv", "Liverpool FC", "LIV", 86, 0xFFB91C1C, 0xFFEAB308),
                        rival("en1_che", "Chelsea FC", "CHE", 83, 0xFF1D4ED8, 0xFFF8FAFC),
                        rival("en1_mun", "Manchester Utd", "MUN", 82, 0xFFDC2626, 0xFF1E293B),
                        rival("en1_tot", "Tottenham", "TOT", 81, 0xFFF8FAFC, 0xFF1E293B),
                        rival("en1_new", "Newcastle Utd", "NEW", 81, 0xFF1E293B, 0xFFF8FAFC),
                        rival("en1_avl", "Aston Villa", "AVL", 80, 0xFF9F1239, 0xFF38BDF8),
                        rival("en1_bha", "Brighton", "BHA", 78, 0xFF2563EB, 0xFFF8FAFC)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "en_2",
                    countryId = "en",
                    name = "EFL Championship",
                    tier = 2,
                    avgOverall = 72,
                    baseBudget = 7_500_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("en2_lee", "Leeds United", "LEE", 75, 0xFFF8FAFC, 0xFFEAB308),
                        rival("en2_bur", "Burnley FC", "BUR", 74, 0xFF9F1239, 0xFF38BDF8),
                        rival("en2_shu", "Sheffield Utd", "SHU", 74, 0xFFDC2626, 0xFF1E293B),
                        rival("en2_sun", "Sunderland", "SUN", 73, 0xFFDC2626, 0xFFF8FAFC),
                        rival("en2_wba", "West Brom", "WBA", 72, 0xFF1E3A8A, 0xFFF8FAFC),
                        rival("en2_nor", "Norwich City", "NOR", 71, 0xFFFACC15, 0xFF16A34A),
                        rival("en2_mid", "Middlesbrough", "MID", 71, 0xFFB91C1C, 0xFFF8FAFC),
                        rival("en2_cov", "Coventry City", "COV", 70, 0xFF38BDF8, 0xFFF8FAFC),
                        rival("en2_wat", "Watford FC", "WAT", 70, 0xFFEAB308, 0xFFDC2626)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "en_3",
                    countryId = "en",
                    name = "EFL League One",
                    tier = 3,
                    avgOverall = 64,
                    baseBudget = 1_900_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("en3_bir", "Birmingham City", "BIR", 67, 0xFF2563EB, 0xFFF8FAFC),
                        rival("en3_wre", "Wrexham AFC", "WRE", 66, 0xFFDC2626, 0xFFF8FAFC),
                        rival("en3_hud", "Huddersfield", "HUD", 65, 0xFF0EA5E9, 0xFFF8FAFC),
                        rival("en3_bol", "Bolton Wanderers", "BOL", 65, 0xFFF8FAFC, 0xFF1E3A8A),
                        rival("en3_cha", "Charlton Athletic", "CHA", 64, 0xFFDC2626, 0xFFF8FAFC),
                        rival("en3_rea", "Reading FC", "REA", 63, 0xFF2563EB, 0xFFF8FAFC),
                        rival("en3_pet", "Peterborough", "PET", 63, 0xFF1D4ED8, 0xFFF8FAFC),
                        rival("en3_bla", "Blackpool FC", "BLA", 62, 0xFFF97316, 0xFFF8FAFC),
                        rival("en3_bar", "Barnsley FC", "BAR", 62, 0xFFDC2626, 0xFFF8FAFC)
                    )
                )
            )
        ),
        CountryCatalog(
            id = "it",
            name = "Italia",
            flagEmoji = "🇮🇹",
            divisions = listOf(
                LeagueDivisionTemplate(
                    id = "it_1",
                    countryId = "it",
                    name = "Serie A",
                    tier = 1,
                    avgOverall = 80,
                    baseBudget = 20_000_000,
                    promotionSpots = 1,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("it1_int", "Inter Milán", "INT", 85, 0xFF1D4ED8, 0xFF1E293B),
                        rival("it1_nap", "SSC Napoli", "NAP", 83, 0xFF0EA5E9, 0xFFF8FAFC),
                        rival("it1_juv", "Juventus", "JUV", 83, 0xFF1E293B, 0xFFF8FAFC),
                        rival("it1_mil", "AC Milan", "MIL", 82, 0xFFDC2626, 0xFF1E293B),
                        rival("it1_ata", "Atalanta", "ATA", 81, 0xFF1D4ED8, 0xFF1E293B),
                        rival("it1_rom", "AS Roma", "ROM", 79, 0xFF9F1239, 0xFFEAB308),
                        rival("it1_laz", "SS Lazio", "LAZ", 79, 0xFF38BDF8, 0xFFF8FAFC),
                        rival("it1_fio", "Fiorentina", "FIO", 78, 0xFF7C3AED, 0xFFF8FAFC),
                        rival("it1_bol", "Bologna FC", "BOL", 77, 0xFFB91C1C, 0xFF1E3A8A)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "it_2",
                    countryId = "it",
                    name = "Serie B",
                    tier = 2,
                    avgOverall = 70,
                    baseBudget = 4_800_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("it2_sas", "Sassuolo", "SAS", 74, 0xFF16A34A, 0xFF1E293B),
                        rival("it2_pis", "Pisa SC", "PIS", 72, 0xFF2563EB, 0xFF1E293B),
                        rival("it2_pal", "Palermo FC", "PAL", 71, 0xFFEC4899, 0xFF1E293B),
                        rival("it2_sam", "Sampdoria", "SAM", 71, 0xFF2563EB, 0xFFDC2626),
                        rival("it2_cre", "Cremonese", "CRE", 70, 0xFFDC2626, 0xFF94A3B8),
                        rival("it2_spe", "Spezia", "SPE", 70, 0xFFF8FAFC, 0xFF1E293B),
                        rival("it2_bar", "SSC Bari", "BAR", 69, 0xFFDC2626, 0xFFF8FAFC),
                        rival("it2_bre", "Brescia", "BRE", 68, 0xFF1D4ED8, 0xFFF8FAFC),
                        rival("it2_mod", "Modena FC", "MOD", 68, 0xFFFACC15, 0xFF1D4ED8)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "it_3",
                    countryId = "it",
                    name = "Serie C",
                    tier = 3,
                    avgOverall = 62,
                    baseBudget = 1_200_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("it3_cat", "Catania FC", "CAT", 65, 0xFFDC2626, 0xFF0EA5E9),
                        rival("it3_pad", "Calcio Padova", "PAD", 64, 0xFFF8FAFC, 0xFFDC2626),
                        rival("it3_vic", "LR Vicenza", "VIC", 64, 0xFFDC2626, 0xFFF8FAFC),
                        rival("it3_pes", "Pescara", "PES", 63, 0xFF38BDF8, 0xFFF8FAFC),
                        rival("it3_ava", "Avellino", "AVE", 63, 0xFF16A34A, 0xFFF8FAFC),
                        rival("it3_ben", "Benevento", "BEN", 62, 0xFFEAB308, 0xFFDC2626),
                        rival("it3_ter", "Ternana", "TER", 62, 0xFF16A34A, 0xFFDC2626),
                        rival("it3_per", "Perugia", "PER", 61, 0xFFB91C1C, 0xFFF8FAFC),
                        rival("it3_spal", "SPAL", "SPA", 60, 0xFF0EA5E9, 0xFFF8FAFC)
                    )
                )
            )
        ),
        CountryCatalog(
            id = "de",
            name = "Alemania",
            flagEmoji = "🇩🇪",
            divisions = listOf(
                LeagueDivisionTemplate(
                    id = "de_1",
                    countryId = "de",
                    name = "Bundesliga",
                    tier = 1,
                    avgOverall = 80,
                    baseBudget = 22_000_000,
                    promotionSpots = 1,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("de1_fcb", "Bayern Múnich", "BAY", 87, 0xFFDC2626, 0xFFF8FAFC),
                        rival("de1_b04", "Bayer Leverkusen", "B04", 85, 0xFF1E293B, 0xFFDC2626),
                        rival("de1_bvb", "Borussia Dortmund", "BVB", 83, 0xFFFACC15, 0xFF1E293B),
                        rival("de1_rbl", "RB Leipzig", "RBL", 82, 0xFFF8FAFC, 0xFFDC2626),
                        rival("de1_vfb", "VfB Stuttgart", "VFB", 80, 0xFFF8FAFC, 0xFFDC2626),
                        rival("de1_sge", "Eintracht Frankfurt", "SGE", 79, 0xFF1E293B, 0xFFDC2626),
                        rival("de1_wob", "VfL Wolfsburg", "WOB", 77, 0xFF16A34A, 0xFFF8FAFC),
                        rival("de1_scf", "SC Freiburg", "SCF", 77, 0xFFDC2626, 0xFF1E293B),
                        rival("de1_bmg", "Mönchengladbach", "BMG", 76, 0xFFF8FAFC, 0xFF16A34A)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "de_2",
                    countryId = "de",
                    name = "2. Bundesliga",
                    tier = 2,
                    avgOverall = 71,
                    baseBudget = 5_200_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("de2_hsv", "Hamburgo SV", "HSV", 74, 0xFF2563EB, 0xFFF8FAFC),
                        rival("de2_koe", "1. FC Köln", "KOE", 74, 0xFFDC2626, 0xFFF8FAFC),
                        rival("de2_her", "Hertha Berlín", "HER", 72, 0xFF1D4ED8, 0xFFF8FAFC),
                        rival("de2_s04", "Schalke 04", "S04", 71, 0xFF1D4ED8, 0xFFF8FAFC),
                        rival("de2_han", "Hannover 96", "H96", 71, 0xFF16A34A, 0xFF1E293B),
                        rival("de2_dus", "Fortuna Düsseldorf", "F95", 71, 0xFFDC2626, 0xFFF8FAFC),
                        rival("de2_kai", "Kaiserslautern", "FCK", 70, 0xFFB91C1C, 0xFFF8FAFC),
                        rival("de2_nur", "1. FC Nürnberg", "FCN", 69, 0xFF9F1239, 0xFFF8FAFC),
                        rival("de2_kar", "Karlsruher SC", "KSC", 69, 0xFF2563EB, 0xFFF8FAFC)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "de_3",
                    countryId = "de",
                    name = "3. Liga",
                    tier = 3,
                    avgOverall = 63,
                    baseBudget = 1_500_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("de3_dre", "Dynamo Dresden", "SGD", 66, 0xFFFACC15, 0xFF1E293B),
                        rival("de3_bie", "Arminia Bielefeld", "DSC", 65, 0xFF1D4ED8, 0xFF1E293B),
                        rival("de3_ros", "Hansa Rostock", "FCH", 64, 0xFF2563EB, 0xFFF8FAFC),
                        rival("de3_m60", "1860 Múnich", "M60", 63, 0xFF38BDF8, 0xFFF8FAFC),
                        rival("de3_ing", "FC Ingolstadt", "FCI", 63, 0xFF1E293B, 0xFFDC2626),
                        rival("de3_cot", "Energie Cottbus", "FCE", 62, 0xFFDC2626, 0xFFF8FAFC),
                        rival("de3_ess", "Rot-Weiss Essen", "RWE", 62, 0xFFDC2626, 0xFFF8FAFC),
                        rival("de3_aac", "Alemannia Aachen", "ALE", 61, 0xFFEAB308, 0xFF1E293B),
                        rival("de3_osn", "VfL Osnabrück", "OSN", 61, 0xFF7C3AED, 0xFFF8FAFC)
                    )
                )
            )
        ),
        CountryCatalog(
            id = "fr",
            name = "Francia",
            flagEmoji = "🇫🇷",
            divisions = listOf(
                LeagueDivisionTemplate(
                    id = "fr_1",
                    countryId = "fr",
                    name = "Ligue 1",
                    tier = 1,
                    avgOverall = 79,
                    baseBudget = 19_000_000,
                    promotionSpots = 1,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("fr1_psg", "Paris SG", "PSG", 86, 0xFF1E3A8A, 0xFFDC2626),
                        rival("fr1_om", "Olympique Marsella", "OM", 81, 0xFFF8FAFC, 0xFF38BDF8),
                        rival("fr1_mon", "AS Mónaco", "ASM", 81, 0xFFDC2626, 0xFFF8FAFC),
                        rival("fr1_lil", "Lille OSC", "LOSC", 80, 0xFFB91C1C, 0xFF1E3A8A),
                        rival("fr1_ol", "Olympique Lyon", "OL", 79, 0xFFF8FAFC, 0xFF2563EB),
                        rival("fr1_nic", "OGC Nice", "NIC", 78, 0xFFDC2626, 0xFF1E293B),
                        rival("fr1_len", "RC Lens", "RCL", 77, 0xFFFACC15, 0xFFDC2626),
                        rival("fr1_ren", "Stade Rennais", "REN", 77, 0xFFDC2626, 0xFF1E293B),
                        rival("fr1_str", "RC Estrasburgo", "RCS", 75, 0xFF2563EB, 0xFFF8FAFC)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "fr_2",
                    countryId = "fr",
                    name = "Ligue 2",
                    tier = 2,
                    avgOverall = 69,
                    baseBudget = 4_200_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("fr2_pfc", "Paris FC", "PFC", 72, 0xFF1E3A8A, 0xFFF8FAFC),
                        rival("fr2_met", "FC Metz", "MET", 72, 0xFF9F1239, 0xFFF8FAFC),
                        rival("fr2_lor", "FC Lorient", "FCL", 71, 0xFFF97316, 0xFF1E293B),
                        rival("fr2_cae", "SM Caen", "SMC", 69, 0xFF1D4ED8, 0xFFDC2626),
                        rival("fr2_gui", "EA Guingamp", "EAG", 69, 0xFFDC2626, 0xFF1E293B),
                        rival("fr2_gre", "Grenoble Foot", "GF38", 68, 0xFF2563EB, 0xFFF8FAFC),
                        rival("fr2_bas", "SC Bastia", "SCB", 68, 0xFF0EA5E9, 0xFFF8FAFC),
                        rival("fr2_ami", "Amiens SC", "ASC", 67, 0xFFF8FAFC, 0xFF1E293B),
                        rival("fr2_aja", "AC Ajaccio", "ACA", 67, 0xFFDC2626, 0xFFF8FAFC)
                    )
                )
            )
        ),
        CountryCatalog(
            id = "ar",
            name = "Argentina",
            flagEmoji = "🇦🇷",
            divisions = listOf(
                LeagueDivisionTemplate(
                    id = "ar_1",
                    countryId = "ar",
                    name = "Liga Profesional",
                    tier = 1,
                    avgOverall = 76,
                    baseBudget = 11_000_000,
                    promotionSpots = 1,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("ar1_riv", "River Plate", "RIV", 80, 0xFFF8FAFC, 0xFFDC2626),
                        rival("ar1_boc", "Boca Juniors", "BOC", 79, 0xFF1E3A8A, 0xFFFACC15),
                        rival("ar1_rac", "Racing Club", "RAC", 78, 0xFF38BDF8, 0xFFF8FAFC),
                        rival("ar1_vel", "Vélez Sarsfield", "VEL", 77, 0xFFF8FAFC, 0xFF1D4ED8),
                        rival("ar1_est", "Estudiantes LP", "EST", 76, 0xFFDC2626, 0xFFF8FAFC),
                        rival("ar1_tal", "Talleres Córdoba", "TAL", 76, 0xFF1E3A8A, 0xFFF8FAFC),
                        rival("ar1_ind", "Independiente", "IND", 75, 0xFFB91C1C, 0xFFF8FAFC),
                        rival("ar1_slo", "San Lorenzo", "SLO", 74, 0xFF1D4ED8, 0xFFDC2626),
                        rival("ar1_ros", "Rosario Central", "ROS", 74, 0xFFFACC15, 0xFF1E3A8A)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "ar_2",
                    countryId = "ar",
                    name = "Primera Nacional",
                    tier = 2,
                    avgOverall = 67,
                    baseBudget = 2_400_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("ar2_san", "San Martín Tuc.", "SMT", 69, 0xFFDC2626, 0xFFF8FAFC),
                        rival("ar2_qui", "Quilmes AC", "QUI", 68, 0xFFF8FAFC, 0xFF1E3A8A),
                        rival("ar2_fer", "Ferro Carril", "FCO", 68, 0xFF16A34A, 0xFFF8FAFC),
                        rival("ar2_chi", "Nueva Chicago", "NCH", 67, 0xFF16A34A, 0xFF1E293B),
                        rival("ar2_col", "Colón Santa Fe", "COL", 68, 0xFFDC2626, 0xFF1E293B),
                        rival("ar2_gim", "Gimnasia Jujuy", "GYJ", 66, 0xFF38BDF8, 0xFFF8FAFC),
                        rival("ar2_all", "All Boys", "ALL", 66, 0xFFF8FAFC, 0xFF1E293B),
                        rival("ar2_atl", "Atlanta", "ATL", 65, 0xFFFACC15, 0xFF1E3A8A),
                        rival("ar2_cha", "Chacarita Jrs", "CHA", 65, 0xFFDC2626, 0xFF1E293B)
                    )
                )
            )
        ),
        CountryCatalog(
            id = "mx",
            name = "México",
            flagEmoji = "🇲🇽",
            divisions = listOf(
                LeagueDivisionTemplate(
                    id = "mx_1",
                    countryId = "mx",
                    name = "Liga MX",
                    tier = 1,
                    avgOverall = 76,
                    baseBudget = 14_000_000,
                    promotionSpots = 1,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("mx1_ame", "Club América", "AME", 80, 0xFFFACC15, 0xFF1E3A8A),
                        rival("mx1_caz", "Cruz Azul", "CAZ", 79, 0xFF2563EB, 0xFFF8FAFC),
                        rival("mx1_tig", "Tigres UANL", "TIG", 78, 0xFFEAB308, 0xFF1E3A8A),
                        rival("mx1_mty", "Rayados Monterrey", "MTY", 78, 0xFF1E3A8A, 0xFFF8FAFC),
                        rival("mx1_tol", "Deportivo Toluca", "TOL", 77, 0xFFDC2626, 0xFFF8FAFC),
                        rival("mx1_chv", "Chivas Guadalajara", "GDL", 76, 0xFFDC2626, 0xFF1D4ED8),
                        rival("mx1_pum", "Pumas UNAM", "PUM", 75, 0xFF1E3A8A, 0xFFEAB308),
                        rival("mx1_pac", "CF Pachuca", "PAC", 75, 0xFF2563EB, 0xFFF8FAFC),
                        rival("mx1_leo", "Club León", "LEO", 74, 0xFF16A34A, 0xFFF8FAFC)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "mx_2",
                    countryId = "mx",
                    name = "Liga de Expansión",
                    tier = 2,
                    avgOverall = 67,
                    baseBudget = 2_800_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("mx2_atn", "Atlante FC", "ATN", 70, 0xFF9F1239, 0xFF1D4ED8),
                        rival("mx2_udg", "Leones Negros", "UDG", 69, 0xFFFACC15, 0xFFDC2626),
                        rival("mx2_cel", "Celaya FC", "CEL", 68, 0xFF2563EB, 0xFFF8FAFC),
                        rival("mx2_mor", "Atlético Morelia", "MOR", 67, 0xFFFACC15, 0xFFDC2626),
                        rival("mx2_min", "Mineros Zacatecas", "MIN", 67, 0xFFB91C1C, 0xFFF8FAFC),
                        rival("mx2_ven", "Venados FC", "VEN", 66, 0xFFFACC15, 0xFF16A34A),
                        rival("mx2_tam", "Tampico Madero", "TAM", 66, 0xFF0EA5E9, 0xFFF8FAFC),
                        rival("mx2_cor", "Correcaminos", "COR", 65, 0xFFF97316, 0xFFF8FAFC),
                        rival("mx2_dor", "Dorados Sinaloa", "DOR", 64, 0xFFEAB308, 0xFF1E293B)
                    )
                )
            )
        ),
        CountryCatalog(
            id = "br",
            name = "Brasil",
            flagEmoji = "🇧🇷",
            divisions = listOf(
                LeagueDivisionTemplate(
                    id = "br_1",
                    countryId = "br",
                    name = "Brasileirão Série A",
                    tier = 1,
                    avgOverall = 78,
                    baseBudget = 17_000_000,
                    promotionSpots = 1,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("br1_fla", "CR Flamengo", "FLA", 82, 0xFFDC2626, 0xFF1E293B),
                        rival("br1_pal", "SE Palmeiras", "PAL", 82, 0xFF16A34A, 0xFFF8FAFC),
                        rival("br1_bot", "Botafogo FR", "BOT", 80, 0xFF1E293B, 0xFFF8FAFC),
                        rival("br1_cam", "Atlético Mineiro", "CAM", 79, 0xFF1E293B, 0xFFF8FAFC),
                        rival("br1_int", "SC Internacional", "INT", 78, 0xFFDC2626, 0xFFF8FAFC),
                        rival("br1_sao", "São Paulo FC", "SAO", 78, 0xFFDC2626, 0xFF1E293B),
                        rival("br1_gre", "Grêmio FBPA", "GRE", 77, 0xFF0EA5E9, 0xFF1E293B),
                        rival("br1_cor", "SC Corinthians", "COR", 77, 0xFFF8FAFC, 0xFF1E293B),
                        rival("br1_flu", "Fluminense FC", "FLU", 76, 0xFF9F1239, 0xFF16A34A)
                    )
                ),
                LeagueDivisionTemplate(
                    id = "br_2",
                    countryId = "br",
                    name = "Brasileirão Série B",
                    tier = 2,
                    avgOverall = 69,
                    baseBudget = 4_000_000,
                    promotionSpots = 2,
                    relegationSpots = 2,
                    rivals = listOf(
                        rival("br2_san", "Santos FC", "SAN", 73, 0xFFF8FAFC, 0xFF1E293B),
                        rival("br2_rec", "Sport Recife", "REC", 71, 0xFFDC2626, 0xFFFACC15),
                        rival("br2_cea", "Ceará SC", "CEA", 70, 0xFF1E293B, 0xFFF8FAFC),
                        rival("br2_goi", "Goiás EC", "GOI", 69, 0xFF16A34A, 0xFFF8FAFC),
                        rival("br2_cor", "Coritiba FC", "CFC", 69, 0xFF16A34A, 0xFFF8FAFC),
                        rival("br2_ame", "América Mineiro", "AME", 68, 0xFF16A34A, 0xFF1E293B),
                        rival("br2_ava", "Avaí FC", "AVA", 67, 0xFF0EA5E9, 0xFFF8FAFC),
                        rival("br2_pon", "Ponte Preta", "PON", 67, 0xFFF8FAFC, 0xFF1E293B),
                        rival("br2_vil", "Vila Nova", "VIL", 66, 0xFFDC2626, 0xFFF8FAFC)
                    )
                )
            )
        )
    )

    fun findDivision(countryId: String, leagueId: String): LeagueDivisionTemplate? =
        countries.firstOrNull { it.id == countryId }?.divisions?.firstOrNull { it.id == leagueId }

    fun findDivisionByTier(countryId: String, tier: Int): LeagueDivisionTemplate? =
        countries.firstOrNull { it.id == countryId }?.divisions?.firstOrNull { it.tier == tier }

    private fun rival(
        id: String,
        name: String,
        shortName: String,
        strength: Int,
        primaryHex: Long,
        secondaryHex: Long
    ) = RivalClubTemplate(id, name, shortName, strength, primaryHex, secondaryHex)
}
