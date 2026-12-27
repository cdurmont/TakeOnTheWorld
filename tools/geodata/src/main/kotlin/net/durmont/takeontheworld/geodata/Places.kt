package net.durmont.takeontheworld.geodata

/** Where something happens, ready to be put at the end of a message: "en Slovénie", "in Slovenia". */
class Place(
    val fr: String,
    val en: String,
)

/** One line per quiz country: key;French;English. French has no reliable rule, so nothing is computed. */
val PLACES: Map<String, Place> =
    """
    AFG;en Afghanistan;in Afghanistan
    AGO;en Angola;in Angola
    ALB;en Albanie;in Albania
    AND;en Andorre;in Andorra
    ARE;aux Émirats arabes unis;in the United Arab Emirates
    ARG;en Argentine;in Argentina
    ARM;en Arménie;in Armenia
    ATG;à Antigua-et-Barbuda;in Antigua and Barbuda
    AUS;en Australie;in Australia
    AUT;en Autriche;in Austria
    AZE;en Azerbaïdjan;in Azerbaijan
    BDI;au Burundi;in Burundi
    BEL;en Belgique;in Belgium
    BEN;au Bénin;in Benin
    BFA;au Burkina Faso;in Burkina Faso
    BGD;au Bangladesh;in Bangladesh
    BGR;en Bulgarie;in Bulgaria
    BHR;à Bahreïn;in Bahrain
    BHS;aux Bahamas;in the Bahamas
    BIH;en Bosnie-Herzégovine;in Bosnia and Herzegovina
    BLR;en Biélorussie;in Belarus
    BLZ;au Belize;in Belize
    BOL;en Bolivie;in Bolivia
    BRA;au Brésil;in Brazil
    BRB;à la Barbade;in Barbados
    BRN;au Brunei;in Brunei
    BTN;au Bhoutan;in Bhutan
    BWA;au Botswana;in Botswana
    CAF;en République centrafricaine;in the Central African Republic
    CAN;au Canada;in Canada
    CHE;en Suisse;in Switzerland
    CHL;au Chili;in Chile
    CHN;en Chine;in China
    CIV;en Côte d'Ivoire;in Ivory Coast
    CMR;au Cameroun;in Cameroon
    COD;en République démocratique du Congo;in the Democratic Republic of the Congo
    COG;en République du Congo;in the Republic of the Congo
    COL;en Colombie;in Colombia
    COM;aux Comores;in the Comoros
    CPV;au Cap-Vert;in Cape Verde
    CRI;au Costa Rica;in Costa Rica
    CUB;à Cuba;in Cuba
    CYP;à Chypre;in Cyprus
    CZE;en Tchéquie;in the Czech Republic
    DEU;en Allemagne;in Germany
    DJI;à Djibouti;in Djibouti
    DMA;à la Dominique;in Dominica
    DNK;au Danemark;in Denmark
    DOM;en République dominicaine;in the Dominican Republic
    DZA;en Algérie;in Algeria
    ECU;en Équateur;in Ecuador
    EGY;en Égypte;in Egypt
    ERI;en Érythrée;in Eritrea
    ESP;en Espagne;in Spain
    EST;en Estonie;in Estonia
    ETH;en Éthiopie;in Ethiopia
    FIN;en Finlande;in Finland
    FJI;aux Fidji;in Fiji
    FRA;en France;in France
    FSM;en Micronésie;in Micronesia
    GAB;au Gabon;in Gabon
    GBR;au Royaume-Uni;in the United Kingdom
    GEO;en Géorgie;in Georgia
    GHA;au Ghana;in Ghana
    GIN;en Guinée;in Guinea
    GMB;en Gambie;in the Gambia
    GNB;en Guinée-Bissau;in Guinea-Bissau
    GNQ;en Guinée équatoriale;in Equatorial Guinea
    GRC;en Grèce;in Greece
    GRD;à la Grenade;in Grenada
    GTM;au Guatemala;in Guatemala
    GUY;au Guyana;in Guyana
    HND;au Honduras;in Honduras
    HRV;en Croatie;in Croatia
    HTI;en Haïti;in Haiti
    HUN;en Hongrie;in Hungary
    IDN;en Indonésie;in Indonesia
    IND;en Inde;in India
    IRL;en Irlande;in Ireland
    IRN;en Iran;in Iran
    IRQ;en Irak;in Iraq
    ISL;en Islande;in Iceland
    ISR;en Israël;in Israel
    ITA;en Italie;in Italy
    JAM;en Jamaïque;in Jamaica
    JOR;en Jordanie;in Jordan
    JPN;au Japon;in Japan
    KAZ;au Kazakhstan;in Kazakhstan
    KEN;au Kenya;in Kenya
    KGZ;au Kirghizistan;in Kyrgyzstan
    KHM;au Cambodge;in Cambodia
    KIR;à Kiribati;in Kiribati
    KNA;à Saint-Christophe-et-Niévès;in Saint Kitts and Nevis
    KOR;en Corée du Sud;in South Korea
    KOS;au Kosovo;in Kosovo
    KWT;au Koweït;in Kuwait
    LAO;au Laos;in Laos
    LBN;au Liban;in Lebanon
    LBR;au Liberia;in Liberia
    LBY;en Libye;in Libya
    LCA;à Sainte-Lucie;in Saint Lucia
    LIE;au Liechtenstein;in Liechtenstein
    LKA;au Sri Lanka;in Sri Lanka
    LSO;au Lesotho;in Lesotho
    LTU;en Lituanie;in Lithuania
    LUX;au Luxembourg;in Luxembourg
    LVA;en Lettonie;in Latvia
    MAR;au Maroc;in Morocco
    MCO;à Monaco;in Monaco
    MDA;en Moldavie;in Moldova
    MDG;à Madagascar;in Madagascar
    MDV;aux Maldives;in the Maldives
    MEX;au Mexique;in Mexico
    MHL;aux îles Marshall;in the Marshall Islands
    MKD;en Macédoine du Nord;in North Macedonia
    MLI;au Mali;in Mali
    MLT;à Malte;in Malta
    MMR;en Birmanie;in Myanmar
    MNE;au Monténégro;in Montenegro
    MNG;en Mongolie;in Mongolia
    MOZ;au Mozambique;in Mozambique
    MRT;en Mauritanie;in Mauritania
    MUS;à Maurice;in Mauritius
    MWI;au Malawi;in Malawi
    MYS;en Malaisie;in Malaysia
    NAM;en Namibie;in Namibia
    NER;au Niger;in Niger
    NGA;au Nigeria;in Nigeria
    NIC;au Nicaragua;in Nicaragua
    NLD;aux Pays-Bas;in the Netherlands
    NOR;en Norvège;in Norway
    NPL;au Népal;in Nepal
    NRU;à Nauru;in Nauru
    NZL;en Nouvelle-Zélande;in New Zealand
    OMN;à Oman;in Oman
    PAK;au Pakistan;in Pakistan
    PAN;au Panama;in Panama
    PER;au Pérou;in Peru
    PHL;aux Philippines;in the Philippines
    PLW;aux Palaos;in Palau
    PNG;en Papouasie-Nouvelle-Guinée;in Papua New Guinea
    POL;en Pologne;in Poland
    PRK;en Corée du Nord;in North Korea
    PRT;au Portugal;in Portugal
    PRY;au Paraguay;in Paraguay
    PSX;en Palestine;in Palestine
    QAT;au Qatar;in Qatar
    ROU;en Roumanie;in Romania
    RUS;en Russie;in Russia
    RWA;au Rwanda;in Rwanda
    SAU;en Arabie saoudite;in Saudi Arabia
    SDN;au Soudan;in Sudan
    SDS;au Soudan du Sud;in South Sudan
    SEN;au Sénégal;in Senegal
    SGP;à Singapour;in Singapore
    SLB;aux îles Salomon;in the Solomon Islands
    SLE;en Sierra Leone;in Sierra Leone
    SLV;au Salvador;in El Salvador
    SMR;à Saint-Marin;in San Marino
    SOM;en Somalie;in Somalia
    SRB;en Serbie;in Serbia
    STP;à Sao Tomé-et-Principe;in São Tomé and Príncipe
    SUR;au Suriname;in Suriname
    SVK;en Slovaquie;in Slovakia
    SVN;en Slovénie;in Slovenia
    SWE;en Suède;in Sweden
    SWZ;en Eswatini;in Eswatini
    SYC;aux Seychelles;in the Seychelles
    SYR;en Syrie;in Syria
    TCD;au Tchad;in Chad
    TGO;au Togo;in Togo
    THA;en Thaïlande;in Thailand
    TJK;au Tadjikistan;in Tajikistan
    TKM;au Turkménistan;in Turkmenistan
    TLS;au Timor oriental;in East Timor
    TON;aux Tonga;in Tonga
    TTO;à Trinité-et-Tobago;in Trinidad and Tobago
    TUN;en Tunisie;in Tunisia
    TUR;en Turquie;in Turkey
    TUV;à Tuvalu;in Tuvalu
    TWN;à Taïwan;in Taiwan
    TZA;en Tanzanie;in Tanzania
    UGA;en Ouganda;in Uganda
    UKR;en Ukraine;in Ukraine
    URY;en Uruguay;in Uruguay
    USA;aux États-Unis;in the United States
    UZB;en Ouzbékistan;in Uzbekistan
    VAT;au Vatican;in Vatican City
    VCT;à Saint-Vincent-et-les-Grenadines;in Saint Vincent and the Grenadines
    VEN;au Venezuela;in Venezuela
    VNM;au Vietnam;in Vietnam
    VUT;au Vanuatu;in Vanuatu
    WSM;aux Samoa;in Samoa
    YEM;au Yémen;in Yemen
    ZAF;en Afrique du Sud;in South Africa
    ZMB;en Zambie;in Zambia
    ZWE;au Zimbabwe;in Zimbabwe
    """.trimIndent().lines().associate { line ->
        val (key, fr, en) = line.split(";")
        key to Place(fr, en)
    }
