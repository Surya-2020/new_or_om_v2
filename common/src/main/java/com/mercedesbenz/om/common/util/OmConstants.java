package com.mercedesbenz.om.common.util;


import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mercedesbenz.om.common.entity.enumerated.StatusState;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OmConstants {

  public static final boolean ACTIVE = true;
  public static final boolean DISABLED = false;
  public static final boolean VISIBLE = true;
  public static final String BUILDABLE = "Buildable";
  public static final String NOT_BUILDABLE = "Not buildable";
  public static final String UTF8 = "UTF-8";
  public static final String BAUMUSTER_PATTERN = "^[a-z]{2}_[A-Z]{2}__(\\d{8})_(\\w{3}).+";
  public static final String YYYY_MM_DD = "yyyy-MM-dd";
  public static final String YYYY_MM = "yyyy-MM";

  public static final String PORTFOLIO_DEACTIVATED="Portfolio model currently deactivated. Please contact KAM";
  public static final String PORTFOLIO_ARCHIVED="Portfolio model currently archived. Please contact KAM";
  public static final String PORTFOLIO_NOT_BUILDABLE="Portfolio model currently not buildable. Please contact KAM";
  public static final String X_API_KEY = "x-api-key";
  public static final String BAD_REQUEST="Bad request. ";
  public static final String CONFIGURATION_DATE = "configurationDate";
  public static final String VIEWS = "views";
  public static final String PRICING_DATE = "pricingDate";
  public static final String SALES_LEVEL = "salesLevel";
  public static final String DATAVERSION = "1";
  public static final String MAX_ALTERNATIVES = "maxAlternatives";
  public static final String FUNCTION_CODE="0000";
  public static final List<String> RECORD_TYPE=List.of("130");
  public static final String GRANT_TYPE="client_credentials";
  public static final String BULK_ORDER_PLACEMENT_PROCESSING_FAILED_MSG="Bulk Order placement processing failed due to ";
  public static final String BULK_ORDER_PLACEMENT_GENERIC_FAILURE_MSG="Bulk Order placement processing failed.";
  public static final String DB_EXCEPTION="error occured while executing database query";
  public static final String BULK_ORDER_BUILDABILITY_CHECK_PROCESSING_FAILED_MSG="Bulk Order buildability check processing failed due to ";
  public static final String CCS_FAILED="CCS call failure";
  public static final String NULL_FIELD="null field";
  public static final String OPTION_CODE_TO_IGNORE = "D";
  public static final String LEGACY_CODE_TYPE_NINE = "9";
  public static final String COLOUR_CODE_TYPE = "2";

  public static final List<Integer> mandatoryColumns = List.of(0,3,4,5,6,7);
  public static final Map<Integer, String> columnMap = Map.of(0, "Portfolio Id", 1, "Baumuster", 2, "NST", 3,
			"Paint", 4, "Code String", 5, "Requested Delivery Date", 6, "Country Code", 7, "Ordering Volume", 8,
			"Comment", 9, "Ext Order Id");
  public static final Map<Integer,String> deltaMap=Map.of(10,"Delta Weight");
  public static final String BWFPS_COLOUR_CODE_TYPE = "C";
  public static final String BWFPS_POLLSTER_CODE_TYPE = "I";
  public static final String BWFPS_GENERAL_CODE_TYPE = "O";
  public static final String BWFPS_COLOUR_CODE_LEADING_CHARS = "MB ";
  public static final String BWFPS_IGNORE_OPTION = "x";

  public static final int BWFPS_FALSCHER_EMPFANGER_TDID = 2100;
  public static final int BWFPS_FALSCHER_FAHRZEUGTYP_TDID = 2101;
  public static final int BWFPS_LACK_PRUFEN_TDID = 2102;
  public static final int BWFPS_EMPTY_BELNR_TDID = 2200;
  public static final int BWFPS_EMPTY_BEDARF_NR_TDID = 2210;
  public static final int BWFPS_EXISTING_BELNR_TDID = 2250;
  public static final int BWFPS_EXISTING_BEDARF_NR_TDID = 2220;
  public static final int BWFPS_EMPTY_VEHICLE_IDOC_TDID = 2260;
  public static final int BWFPS_ADDED_OPTIONS_TDID = 2300;
  public static final int BWFPS_ADDED_AND_REMOVED_OPTIONS_TDID = 2500;
  public static final int BWFPS_INVALID_CCS_RESPONSE_TDID = 1000;
  public static final int BWFPS_PRICE_VALIDATION_FAILED_TDID = 2107;
  public static final int BWFPS_ABH_NOT_ORDER_AVAILABLE = 2108;
  public static final int BWFPS_PORTFOLIO_IS_NOT_BUILDABLE_TDID = 2110;
  public static final int BWFPS_PORTFOLIO_IS_HIDDEN_TDID = 2112;
  public static final int BWFPS_PORTFOLIO_HAS_INVALID_CODES_TDID = 2111;
  public static final int BWFPS_KURZ_LIEFDATUM_TDID = 2105;
  public static final int BWFPS_LIEFDATUM_WITHIN_VALIDITY_PERIOD_TDID = 2106;
  public static final int BWFPS_CODE_DUPLICATE_TDID = 2109;

  public static final String BWFPS_FALSE_ADDRESS = "Falscher Empfänger";
  public static final String BWFPS_FALSE_VEHICLE_TYPE = "Falscher Hersteller Bestellcode";
  public static final String BWFPS_FALSE_COLOR = "Farbnummer Format prüfen: {0}";
  public static final String BWFPS_CODE_DUPLICATE_MESSAGE = "Bestellung enthält Duplikate: {0}";
  public static final String BWFPS_INVALID_CCS_RESPONSE_MESSAGE = "Bitte wenden Sie sich an Ihren Key Account Manager";
  public static final String BWFPS_ERROR_ABH_NOT_ORDER_AVAILABLE = "Code(s) {0} aktuell nicht verfügbar";
  public static final String BWFPS_RECIPIENT_CODE = "Incorrect recipient code";
  public static final String BWFPS_EMPTY_BELNR = "IDOC Belegnummer ist leer";
  public static final String BWFPS_EMPTY_BEDARF_NR = "IDOC Bedarfnummer ist leer";
  public static final String BWFPS_UPDATE_STATUS_BLOCKED = "Bedarfnummer {0} hat eine aktive Bestellung";
  public static final String BWFPS_EXISTING_BELNR = "IDOC Belegnummer {0} hat aktive Bestellung mit Kommissionsnummer";
  public static final String BWFPS_EXISTING_BEDARF_NR = "Bedarfnummer {0} hat eine aktive Bestellung mit einer Kommissionsnummer";
  public static final String BWFPS_EXT_REF_NUM_EXISTS = "Order failed: External reference number already exists {0}";
  public static final String BWFPS_EMPTY_VEHICLE_IDOC = "IDOC enthält keine Positionen";
  public static final String BWFPS_ERROR_STATUS = "Error";

  public static final String BWFPS_LEASING = "Leasing";
  public static final String MESTYPE = "BBKP_RESPONSE";
  public static final Map<String, Integer> BWFPS_OPTIONS_CODE_TYPE_MAPPING = Map.of(
      "C", 2,
      "I", 0,
      "O", 0);

  public static final Map<String, String> BWFPS_CN_FIRST_DIGIT = Map.of(
      "420", "8",
      "447", "5",
      "907", "7",
      "910", "7");

  public static final String DUPLIKATS_CODE_GRUPPE_LEVEL1 = "Duplikatscodegruppe Level 1";

  public static final String DEFAULT_CURRENCY = "EUR";
  public static final String DEFAULT_WEIGHT = "kg";
  public static final String EURO_SYMBOL = "\u20AC";

  public static final double ZERO = 0.0D;
  public static final Integer ZERO_VALUE=0;
  public static final String DEFAULT_CATEGORY_NAME = "Unknown";
  public static final String PERCENT = "%";
  public static final String ZERO_WEIGHT = "0.0";
  public static final String KG = "kg";

  public static final String TECH_DATA = "TechData";

  public static final String BLANK = "";
  public static final String COLOR_CODE_PREFIX = "MB ";
  public static final String BUILDABILITY_CHECK_FAILED = "Buildability check failed";
  public static final String DE_MARKET_CODE = "080";
  public static final String FINANCING_KU = "KU";
  public static final String FINANCING_CG = "CG";
  public static final String A3 = "A3";
  public static final String ENDAUSLIEFERUNGSKONTROLLE = "Endablieferungskontrolle (EAK)";
  public static final String UB = "UB";
  public static final String FB = "FB";
  public static final String RECHNUNGS_TEXT_FIRST = "Fahrzeughandling durch Dienstleister";
  public static final String RECHNUNGS_TEXT_SECOND = "Firma A.S.C gemäß Angebot vom 07.12.2022";
  public static final String S01R = "S01R";
  public static final String S02R = "S02R";
  public static final String N2 = "N2";
  public static final String DE_MARKET_CODE_AFAB = "200";
  public static final String ORDERING_API = "Ordering API";
  public static final String UI = "UI";
  public static final String DELIVERY_PLAN = "Delivery Plan";

  public static final String PRICE_PATTERN = "%(,.2f €";
  public static final String PRICE_UTILS_PATTERN = "%.2f";
  public static final String DOT = "\\.";
  public static final String COMMA = ",";
  public static final String COMMA_SPACE = ", ";
  public static final String POINT = ".";
  public static final String HYPEN_WITH_SPACE=" - ";
  public static final String BULK_ORDER_REQUEST="Bulk Order Request";
  public static final String SPACE = " ";
  public static final String EMPTY="";

  public static final String DASH = "-";
  public static final String UNDERSCORE = "_";
  public static final String WILDCARD = "*";
  public static final String ABH_LEGACY_CODE_TYPE = "5";
  public static final String RUCKRUSTUNG_LEGACY_CODE_TYPE = "6";
  public static final String HILFSCODE_LEGACY_CODE_TYPE = "7";
  public static final String RETURN_COSTS_OPTION_CODE = "B61R";


  public static final List<String> LEGACY_CODE_TYPES = List.of("5", "6", "7", "9");
  public static final String BBC_FAILURE = "Buildability Check Failure: ";

  public static final String CCS_BBC_FAILURE = "CCS Buildability Check Failure: ";
  public static final String CHECK_FAILURE = "Check Failure: ";
  public static final String PORTFOLIO_MODEL_NOT_BUILDABLE = "Portfolio model currently not buildable";
  public static final String ONE = "1";
  public static final String TWO = "2";
  public static final String F = "F";
  public static final String DAP = "DAP";

  public static final String YYYY_MM_DD_DOT = "yyyy.MM.dd";
  public static final String YYYY_MM_DOT = "yyyy.MM";
  public static final String DD_MM_YYYY = "dd.MM.yyyy";
  public static final String DDMMYYYY_EXCEL_FORMAT = "dd/MM/yyyy";
  public static final String DDMMYYYY = "ddMMyyyy";
  public static final String YYYYMMDD_HHMM = "yyyyMMdd_HHmm";
  public static final String MM_YYYY = "MM.yyyy";
  public static final String MM_YYYY_EXCEL_FORMAT = "MM/yyyy";

  public static final String DD_MM_YYYY_HH24_MM_SS = "dd.MM.yyyy HH:mm:ss";
  public static final String DD_MM_YYYY_HH24_MM = "dd.MM.yyyy HH:mm";

  public static final DateTimeFormatter DATE_FORMATTER_GB = DateTimeFormatter
      .ofPattern(YYYY_MM_DD_DOT);
  public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DD_MM_YYYY);
  public static final DateTimeFormatter MONTH_FORMATTER_GB = DateTimeFormatter
      .ofPattern(YYYY_MM_DOT);
  public static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern(MM_YYYY);
  public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter
      .ofPattern(DD_MM_YYYY_HH24_MM);


  public static final String COMMISSION_NUMBER = "Commission number";
  public static final String CHANGEABILITY_DATE="Changeability Date";
  public static final String CANCELLATION_DATE="Cancellation Date";
  public static final String CALCULATED_COMPLETION="Calculated Completion";
  public static final String CALCULATED_COMPLETION_MONTH="Calculated Completion Month";
  public static final String INVOICE_DATE="Invoice Date";
  public static final String INVOICE_NUMBER="Invoice Number";
  public static final String REQUEST_DELIVERY_PERIOD="Requested Delivery Period";
  public static final String LAST_MODIFIED="Last Modified";
  public static final String STATUS_DESCRIPTION="Status Description";
  public static final String CODES="Codes";
  public static final String INIT_ORDER_CONFIG="Init. Order Configuration";
  public static final String ADDED_CODES="Added Codes";
  public static final String ADDED_CODES_DESCRIPTION="Added Codes Description";
  public static final String REMOVED_CODES="Removed Codes";
  public static final String REMOVED_CODES_DESCRIPTION="Removed Codes Description";
  public static final String COLOR_DESCRIPTION="Color Description";
  public static final String DELTA_WEIGHT_KG="Delta Weight (kg)";
  public static final String TARGET_COUNTRY_CODE="Target Country Code";
  public static final String TARGET_COUNTRY_DESCRIPTION="Target Country Description";
  public static final String PRICING_COUNTRY="Pricing Country";
  public static final String PRICING_COUNTRY_DESCRIPTION="Pricing Country Description";
  public static final String BASE_VEHICLE_DISCOUNT_PERCENTAGE="Base Vehicle Discount (in %)";
  public static final String OPTION_DISCOUNT="Option Discount (in %)";
  public static final String BASE_VEHICLE_PRICE="Base Vehicle Price";
  public static final String TOTAL_OPTION_PRICE="Total Option Price";
  public static final String PAINT_PRICE="incl. Paint Price";
  public static final String BODYBUILDER_PRICE="incl. Bodybuilder Work Price";
  public static final String RETURN_COST="incl. Return Cost (LFA)";
  public static final String TRANSPORTATION_COST="incl. Transportation Cost";
  public static final String TOTAL_OPTION_PRICE_DISCOUNT="Total Option Price disc.";
  public static final String TOTAL_VEHICLE_PRICE_DISCOUNT="Total Vehicle Price disc.";
  public static final String FACTORY_TRANSPORTATION_COST="incl. Factory Transportation Cost";
  public static final String FACTORY_ORDER_VALUE="Factory Order Value";
  public static final String TOS="TOS Key";
  public static final String DELIVERY_LOCATION="Delivery Location";
  public static final String PLANNED_DELIVERY_DATE="Planned Delivery Date";
  public static final String PLANNED_DELIVERY_DATE_LEAD_TIME="Planned Delivery Date incl. Lead Time";
  public static final String DELIVERY_DATE_QUOTA="Delivery Date Quota";
  public static final String PLANT_ID="Plant ID";
  public static final String PLANT_DESCRIPTION="Plant Description";
  public static final String PRODUCTIONS_NR="Produktions-Nr.";
  public static final String PRODUCTION_START="Production Start";
  public static final String PRODUCTION_COMPLETED="Production Completed";
  public static final String VEHICLE_DISPATCHED="Vehicle Dispatched";
  public static final String PDI="PDI";
  public static final String BANK_STATUS_FINAL="Bank Status Final";
  public static final String REGISTRATION_CERTIFICATE="Registration Certificate";
  public static final String REGISTRATION_CERTIFICATE_DISPATCH_DATE="Registration Certificate Dispatch Date";
  public static final String LEASING="Leasing";
  public static final String ERROR_MSG="Error Message";
  public static final String COMMENT="Comment";

  public static final String PLAN_CUSTOMER_HANDOVER="dlt_plan_customer_handover";
  public static final String IBIS_NUMBER="IBIS number";
  public static final String ABH_PARTNER="ABH Partner";
  public static final String BUILDING_DATA="Building (backend data)";
  public static final String STREET_DATA="Street (backend data)";
  public static final String ZIP="ZIP Code (backend data)";
  public static final String LOCATION_DATA="Location (backend data)";
  public static final String STOCK_VEHICLE_NUMBER = "Stock vehicle number";
  public static final String CUSTOMER_LEGAL_NAME = "Customer legal name";
  public static final String CUSTOMER_NUMBER = "Customer number";

  public static final String BAUMUSTER = "Baumuster";
  public static final String NST="NST";
  public static final String BASE_VEHICLE_DISCOUNT="Base Vehicle Price disc.";
  public static final String TOTAL_EXTRA_PRICE="Total Extra's Price";
  public static final String TOTAL_VEHICLE_PLUS_EXTRAS="Total Vehicle Price disc. incl Extras";
  public static final String TOTAL_VEHICLE_PRICE="Total Vehicle Price";
  public static final String ORDER_DATE ="Order Date";
  public static final String STATUS="Status";
  public static final String PORTFOLIO_MODEL_NAME="Portfolio Model Name";
  public static final String TARGET_COUNTRY = "Consuming market";
  public static final String DELTA_WEIGHT = "Delta Weight";
  public static final String TRANSPORT_ORT = "Transport ort";
  public static final String S01R_PRICE = "S01R code price";
  public static final String S02R_PRICE = "S02R code price";
  public static final String NET_VEHICLE_PRICE = "Net vehicle price";
  public static final String FRAME_CONTRACT = "Unique frame contract";
  public static final String OPTION_CODES = "Option codes";
  public static final String COLOR_CODE = "Color code";
  public static final String TOS_KEY = "Tos key";
  public static final String PRIME_CONTRACTORSHIP_TYPE = "primeContractorshipType";
  public static final String VEHICLE_BODY_TYPE_KEY = "vehiclebodyTypeKey";
  public static final String VEHICLE_BODY_TYPE_NAME = "vehiclebodyTypeName";
  public static final String RELEASE_DATE = "releaseDate";
  public static final String RELEASE_NUMBER = "releaseNumber";
  public static final String MODDING_CENTER_OF_GR = "moddingCenterOfGravity";
  public static final String ABH_NAME = "abhName";
  public static final String PARTNER_STATUS = "partnerStatus";
  public static final String ABH_NUMBER = "abhNumber";
  public static final String PROCESS_ID = "processId";
  public static final String MODDING_TIME = "moddingTime";
  public static final String SUBJECT = "subject";
  public static final String OFFER_DETAILS = "offerDetails";
  public static final String OFFER_DATE = "offerDate";
  public static final String WARRANTY_TR = "warrantyTransfer";

  public static final String BERLIN_TIME_ZONE = "Europe/Berlin";
  public static final String UTC_TIME_ZONE ="UTC";
  public static final String RPA_NAME = "T-800";
  public static final String HERMES_NAME = "Hermes";


  public static final String DEFAULT_PRICE = "0,00 EUR";
  public static final String AFAB_DATE_PATTERN = "dd.MM.yyyy";
  public static final String DISP = "DISP";
  public static final String ZERO_CODE_TYPE = "0";
  public static final int BAUMUSTER_PREFIX_LEN = 4;
  public static final String ZERO_PRICE = "0,00 €";

  public static final String BERLIN_TIMEZONE = "Europe/Berlin";

  public static final String CSV_FILE_NAME_TIMESTAMP = "yyyyMMdd_HHmm";
  public static final String SALES_KPI_FILE_NAME_TIMESTAMP = "yyyyMMdd";
  public static final String ROLE_DELIMITER = "$";
  public static final String ROLE_PREFIX_DELIMITER = ".";
  public static final String JWT_ROLE_NAME = "scoped_entitlement";
  public static final String JWT_AUTHORIZATION_GROUP = "authorization_group";
  public static final String PREFIX_INSTEAD_OF_DEFAULT_ROLE = "";
  public static final List<String> WARNINGS_FOR_BESTATIGEN = List.of("BITTE BESTÄTIGEN",
      "[CONFIRMBEST]");

  public static final DateTimeFormatter DD_MM_YYYY_DTF = DateTimeFormatter.ofPattern(DD_MM_YYYY);

  public static final DateTimeFormatter YYYY_MM_DD_DTF = DateTimeFormatter.ofPattern(YYYY_MM_DD);

  public static final DateTimeFormatter DDMMYYYY_EXCEL_FORMAT_DTF = DateTimeFormatter.ofPattern(
      DDMMYYYY_EXCEL_FORMAT);
  public static final DateTimeFormatter MM_YYYY_DTF = DateTimeFormatter.ofPattern(MM_YYYY);
  public static final DateTimeFormatter MM_YYYY_EXCEL_FORMAT_DTF = DateTimeFormatter.ofPattern(
      MM_YYYY_EXCEL_FORMAT);
  public static final String REQUESTED_DELIVERY_DATE_FROM = "Requested delivery date from";
  public static final String ORT = "Ort";
  public static final String QUANTITY_DISCOUNT_NUMBER = "Quantity discount number";
  public static final String STOCK_VEHICLE_NUMBER_PATTERN = "^\\d{9}$|^\\d\\s*-\\s*\\d{3}\\s*\\d{5}$";

  public static final String VS11 = "VS11";
  public static final String VS20 = "VS20";
  public static final String VS30 = "VS30";
  public static final String SR1 = "SR1";
  public static final String SR0 = "SR0";
  public static final String M = "M";

  public static final String AFAB_COOKIE_NAME = "TEX_INTERNET";

  public static final String DEFAULT_LANGUAGE = "en";
  public static final String GERMAN_LANGUAGE = "de";

  public static final String GERMANY_ISO_CODE = "DE";

  public static final int ONE_WEEK = 1;
  public static final String PORTFOLIO = "Portfolio";

  public static final String UNKNOWN_ELEMENT_IN_VEHICLE_EQUIPMENTS_LIST = "Unknown element in vehicleConfigurationEquipment list";
  public static final String PORTFOLIO_MODEL_NOT_AVAILABLE_ON = "This portfolio model is not available on ";
  public static final String UNKNOWN_STATUS_CODE = "Unknown status code";

  public static final String VALIDATION_FAILED = "Validation failed";
  public static final String VALIDATION_ERROR = "validationError";


  public static final String YES = "Yes";
  public static final String FAILED_TO_LOAD_CONFIGURATION = "Failed to load configuration";

  public static final String BWFPS = "BWFPS";

  public static final String PLUS = "+";

  public static final String MINUS = "-";
  public static final DateTimeFormatter MM_DD_YYYY = DateTimeFormatter.ofPattern("MM/dd/yyyy");
  public static final String ACTIVATED = "Activated";
  public static final String DEACTIVATED = "Deactivated";
  public static final String COLON = ":";
  public static final char SEMICOLON = ';';
  public static final String CONTRACT_NUMBER_PLACEHOLDER = "anbei finden Sie neue CSV-Datensätze:";
  public static final String CSV_GAP = null;
  public static final String FARBE = "FARBE";
  public static final String LF3 = "LF3";
  public static final String POLSTER = "POLSTER";
  public static final String POLSTERCODES = "Polstercodes";
  public static final String UPHOLSTERIES = "UPHOLSTERIES";
  public static final String LOGO = "LOGO";
  public static final String LF2 = "LF2";
  public static final String LFA = "LFA";
  public static final List<String> LEGACY_CODES = List.of("5", "6", "7", "9", "D");
  public static final String FZG_BASIS = "FZG-BASIS";
  public static final int STANDARD_OPTION_CODE = 0;
  public static final String LEGACY_CODE_NINE = "9";
  public static final String TENDER_FRAMEWORK_CONTRACT_CSV_FILENAME = "%s_%s.csv";
  public static final String B04R = "B04R";
  public static final String B34R = "B34R";
  public static final String B57R = "B57R";
  public static final String B27R = "B27R";
  public static final String X = "x";
  public static final String PDF = "PDF";
  public static final String ATTACHMENT_PDF_TEMPLATE_PATH = "pdf/sales_order_template";
  public static final String MERCEDES_LOGO_IMAGE = "data:image/png;base64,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";
  public static final Map<String, String> BWFPS_CLIENT_CONTACT = Map.of(
      "company", "BwFuhrparkService GmbH",
      "street", "Brüsseler Str. 13",
      "postalCode", "53842",
      "city", "Troisdorf",
      "recipient", "Leiter Einkauf",
      "mbvs", "1111"
  );
  public static final String SALES_KPI_MONTHLY_REPORT_FILENAME = "%s Monthly Sales KPI";

  public static final String LOG_START = "#START";
  public static final String LOG_END = "#END";

  public static final String PROCESS_RPA = "RPA";
  public static final String PROCESS_DC = "DC";
  public static final String PROCESS_CESAR = "DC";
  public static final String ES="ES";
  public static final String PROCESS_DELIVERY_PLAN = "DP";
  public static final String PROCESS_MD_VALIDATION = "MDV";
  public static final String PROCESS_ORDER = "ORDER";
  public static final String PROCESS_GENERIC_ORDER = "ORDER_GENERIC";
  public static final String PROCESS_BWFPS_ORDER = "ORDER_BWFPS";
  public static final String PROCESS_BUILDABILITY_CHECK = "BBKP";
  public static final String PROCESS_BWFPS_BUILDABILITY_CHECK = "BBKP_BWFPS";
  public static final String PROCESS_ALTERNATIVES = "ALTERNATIVES";
  public static final String PROCESS_HEALTHCHECK = "HEALTH";
  public static final String PROCESS_FAILED_VANDC = "FAILED_VANDC_REPLICATION";
  public static final String PROCESS_VANDC_DATA = "VANDC_DATA";
  public static final String PROCESS_GET_ORDER = "GET_ORDER";
  public static final String PROCESS_UPDATE_ORDER = "PUT_ORDER";
  public static final String PROCESS_GET_MASTERDATA = "GET_MASTERDATA";
  public static final String PROCESS_GET_CONSTRAINTS = "GET_CONSTRAINTS";
  public static final String PROCESS_NIGHTLY_JOB = "NIGHTLY";
  public static final String PROCESS_NIGHTLY_BUILDABILITY_JOB = "NIGHTLY_BUILDABILITY";
  public static final String PROCESS_NIGHTLY_OPTIONAL_CODE_JOB = "NIGHTLY_OPTIONAL_CODE";
  public static final String PROCESS_NIGHTLY_NOTIFICATION_JOB = "NIGHTLY_NOTIFICATION";
  public static final String PROCESS_SOD_NOTIFICATION_JOB = "SOD_NOTIFICATION";
  public static final String PROCESS_BULK_ORDER = "BULK_ORDER_PROCESSING";
  public static final String PROCESS_MONTHLY_SALES_KPI_JOB = "MONTHLY_SALES_KPI";
  public static final String SUBPROCESS_CREATE = "CREATE";
  public static final String SUBPROCESS_REPLICATE = "REPLICATE";
  public static final String SUBPROCESS_RESPONSE = "RESPONSE";
  public static final String SUBPROCESS_UPDATE = "UPDATE";
  public static final String SUBPROCESS_APPROVE = "APPROVE";

  public static final String TYPE_SESSION = "SESSION";
  public static final String TYPE_MASTERDATA = "MASTERDATA";
  public static final String TYPE_CONSTRAINT = "CONSTRAINT";
  public static final String TYPE_ORDER = "ORDER";
  public static final String TYPE_DELIVERY_PLAN = "DELIVERYPLAN";
  public static final long AFAB_PROCESS_COUNT_INIT_VALUE = 0L;
  public static final long AMENDMENT_INITIAL_VERSION_NO=0L;
  public static final String MAX_ALTERNATIVES_COUNT = "12";
  public static final String BWFPS_CSV_PRICE_PATTERN = "%.0f";
  public static final String SPECIAL_EQUIPMENT = "SPECIAL_EQUIPMENT";
  public static final String MASTERDATA_PORTFOLIO_XLSX_SHEETNAME = "%s_%s_Portfolio";
  public static final String DELIVERY_PLAN_XLSX_SHEETNAME = "%s %s_Delivery Plan_Framework Contract %s";

  public static final String SEND_TO_AFAB_TOS_KEY_NOT_EXIST_ERROR_MSG = "Sending to AFAB not possible. Please provide the delivery location for the respective baumuster ";
  public static final String DELIVERY_LOCATION_TOS_KEY_INFO_MSG = "Delivery Location successfully deleted, but existing Portfolios need TOS keys for order processing.";
  public static final String DELIVERY_PLAN_DELETE_MSG = "Delivery location successfully deleted";
  public static final String BELEGNUMMER = "Belegnummer";
  public static final String BUILDING = "Building";
  public static final String STREET = "Street";
  public static final String ZIPCODE = "Zipcode";
  public static final String LOCATION = "Location";

  public static final String LAUFLEIST = "Laufleist";

  public static final String LAUFZEIT = "Laufzeit";

  public static final String RATE = "Rate";

  public static final String VPREI = "Vprei";

  public static final String LEASFAKTOR = "Leasfaktor";

  public static final String FAKTOR = "Faktor";
  public static final String ATTACHMENT_CARLIST_XLSX_SHEETNAME = "%s_Cars_Liste";
  public static final String COMPLETE_SALES_KPI_SHEETNAME = "%s_Complete_Sales_KPI";
  public static final String MONTHLY_SALES_KPI_SHEETNAME = "%s_Monthly_Sales_KPI";


  public static final String RETROFITTING_LEGACY_CODE = "6";
  public static final int MAXIMAL_ABH_SCOPE_NUMBER = 3;
  public static final int MAXIMAL_ABH_SCOPE_AND_N3_RELATED_PRICE_NUMBER = 5;
  public static final String NO_PURCHASE_NUMBER = "nicht vorhanden";
  public static final String ZNB_BANF_PURCHASE_NUMBER = "ZNB-BANF";
  public static final String DEALER_FITTED_OPTIONS = "Extra Costs";
  public static final String UNKNOWN_OPTION_CODE = "Unknown codes";
  public static final String GB_MARKET_CODE = "537";
  public static final String SUCCESSFUL = "Succesful";
  public static final String UNSUCCESSFUL = "Unsuccesful";
  public static final String NOT_TESTED = "Not Tested";

  public static final String CONSUMING_MARKET_501 = "501";
  public static final String CONSUMING_MARKET_507 = "507";
  public static final String CONSUMING_MARKET_509 = "509";
  public static final String CONTINGENCY_DATA_SAVED = "Contingency data is saved with id:";
  public static final String REQUEST_MISSING_COLOR_CODE = "Request is missing a color code";
  public static final Set<String> AVD_CODE_TYPES = Set.of("5", "6", "7", "9", "K", "O");
  public static final String SELLING_ORGANIZATION_MOC = "MOC Direct Sales";
  public static final long RPD_DAYS_RANGE_VALUE = 5;
  public static final String OR_SYSTEM_ID = "OR";
  public static final String GB_PLANT_ID = "GB01";
  public static final String ES_PLANT_ID="ES06";
  public static final long RHD_DAYS_RANGE_VALUE = 14;
  public static final long LAD_DAYS_RANGE_VALUE = 30;
  public static final String PORTFOLIO_DISABLE_MESSAGE = "No activation of selected portfolio model(s) allowed. New deal(s) required";
  public static final String STANDARD = "SST";
  public static final String SELECTED = "SSL";
  public static final Set<String> LEGACY_CODE_TYPES_2 = Set.of("5", "6", "7", "9", "D", "O");
  public static final String EXTRA_COSTS = "Extra Costs";
  public static final String TRANSPORTATION_COSTS="Transportation costs";
  public static final Set<String> CESAR_CODE_TYPES = Set.of("5", "6", "7", "9", "O", "D", "K", "S");
  public static final Set<String> LEGACY_ES_CODE_TYPES = Set.of("5", "6", "7", "9", "O", "D", "K", "S","Q");
  public static final String SIXT = "Sixt";
  public static final String MDD_INTERNAL_DATA_EXPORT = "mdd_internal_data_export";
  public static final String MDD_EXTERNAL_DATA_EXPORT = "mdd_external_data_export";
  public static final String SOD_HQ_INTERNAL_DATA_EXPORT = "sod_hq_internal_data_export";
  public static final String SOD_UK_INTERNAL_DATA_EXPORT = "sod_uk_internal_data_export";
  public static final String OM_HQ_EXTERNAL_DATA_EXPORT = "om_hq_external_data_export";
  public static final String OM_UK_EXTERNAL_DATA_EXPORT = "om_uk_external_data_export";
  public static final String DP_DATA_EXPORT = "dp_data_export";
  public static final String ORDER_NOT_FOUND = "Order not found";
  public static final String PRICE_CHANGED_ERROR = "Price changed";
  public static final String ANGULAR_BRACKET = "<";
  public static final String DEALER_ORDER_SEQUENCE_NAME = "dealer_order_number_seq";
  public static final Set<String> CODES_TYPES_FOR_VARIENT_KEY = Set.of("6", "7");
  public static final String LEGACY_CODE="Q";
  public static final Set<String> VARIENT_KEY_CODES=Set.of("5","6","7");
  public static final String VARIENT_KEY_1 = "LO";
  public static final String VARIENT_KEY_2 = "L1";
  public static final String VARIENT_KEY_3="O";

  public static final String CESAR_FACTORY_ORDER_STATUS_KEY = "Factory order status";
  public static final String CESAR_PRIMARY_STATUS_KEY = "Cesar primary status";
  public static final String CESAR_SECONDARY_STATUS_KEY = "IDR";
  public static final String CESAR_VEHICLE_IDENTIFIER_EXISTS = "Y";
  public static final String CESAR_VEHICLE_IDENTIFIER_NONEXISTENT = "N";
  public static final Set<String> CESAR_VEHICLE_IN_PRODUCTION_CODE_VALUES = Set
      .of("AW", "RE", "LA", "LE", "SE", "BA");
  public static final Set<String> CESAR_PRODUCTION_COMPLETED_CODE_VALUES = Set.of("SA", "SL");
  public static final String CESAR_WORKBOX_ERROR_CODE_MESSAGE = "E11 Vehicle is in IDR or E10 Partially confirmed";
  public static final String CESAR_FACTORY_ORDER_NOT_CONFIRMED_MESSAGE = "E09 Order not confirmed by factory";
  public static final String CESAR_VEHICLE_DISPATCHED_VALUE = "LVDP";
  public static final String CESAR_FACTORY_ORDER_CONFIRMED_STATUS = "LFOC";
  public static final String CESAR_FACTORY_ORDER_NOT_CONFIRMED_STATUS = "LFON";

  public static final Set<String> VANBDI_MARKETS = Set.of("507", "509");

  public static final int AMENDMENT_RETRY_LIMIT = 4;
  public static final String ORDER_CONFIRMATION_FLAG="2";
  public static final String RETURN_CODE_KEY = "returnCode";
  public static final String DISPOSITIVE_EQUALS_PRODUCTIVE_KEY = "dispositiveEqualsProductive";
  public static final String SPLIT = ",\\s*";
  public static final String CODE_VALIDATION_ERROR_MSG = "Entry cannot be saved because it contains steering code(s) ";
  public static final String BAUMUSTER_VALIDATION_ERROR_MSG = "Duplicate values found. Please provide unique values.";
  public static final String WEEKLY="Week";
  public static final String MONTHLY="Month";

  public static final String WORKBOX_KEY = "workbox";
  public static final String SEMI_COLON = ";";
  public static final String POSITIVE_RETURN_CODE="0000";
  public static final String BROADCAST_TO_USER= "Broadcast to user: ";
  public static final String SLASH_SPLIT= "/\\s*";
  public static final String PERCENT_ZERO_TEN_DEE= "%010d";
  public static final String UNKNOWN_BAUMUSTER_PREFIX = "Unknown baumuster prefix: ";
  public static final String THOUSAND_SEPERATOR_FORMAT = "#,##0.00";;
  public static final String MDD_CURRENT_MSG= "MDD - There are currently ";
  public static final String MDD_CURRENT_BULK_ORDER_MSG="MDD - Bulk Orders were placed.";
  public static final String MDD_BUILDABILITY_CHECK_MSG="MDD - Buildability check successfully performed and ";
  public static final String SOD_FAILED_ORDER_CONFIRMATION_MSG="SOD - The Order Confirmation for ";
  public static final String SOD_CURRENT_MSG= "SOD - There are currently ";
  public static final String TRUE="true";
  public static final String AMENDMENT_REQUEST_SENT="Amendment request sent";
  public static final String OA_CURRENT_MSG = "OA - There are ";
  public static final Set<Integer> ORDER_MATCHING_ORDERING_MARKETS = Set.of(507,577);
  public static final Integer ES_MARKET_CODE=577;
  public static final String CANCELLATION_CODE = "9";
  public static final String EXT="EXT";
  public static final String BAUMUSTER_VALIDATION_CONFLICT_ERROR_MSG="Enter either one 4-digit wildcard or multiple 8-digit Baumusters without overlap.";
  public static final String CUSTOMER_INFO_ERROR_MSG="Saving is not possible. Please provide the FLC in Stock / Customer Order Info via Control Tables";
  public static final String SAMPLE_BAUMUSTER_SPAIN="4477";
  public static final List<String> CESAR_RETRIGGER_ERROR_CODES=List.of("E13","E14");
  public static final String MSG_PREFIX="Delivery Plan Approval and Order Creation failed due to ";
  public static final List<String> CUSTOMERINFO_FIELDS=List.of("BillingAccount","Dealer","VehicleUsage","FLC");
  public static final List<String> ADDITIONAL_FIELDS=List.of("Baumuster","NST","BaumusterDescription","BaumusterPrice","PricingDate","Country","LanguageKey");
  public static final List<String> ORDER_FIELDS=List.of("CommissionNumber","CustomerOrderNumber","RhdFrom","RhdTo");
  public static final String NST_MAPPING_DELETION_MSG = "NST Mapping Successfully Deleted";
  public static final String AUTOMATED_ERROR_MSG="Automated order transmission failed for {}, message = {}";
  public static final String ORDER_MATCHING_MSG="The order is applicable for pre booking through order matching";
  public static final int MAX_ORDER_NUMBER_LENGTH = 34;
  public static final String AFAB_FAILURE_MSG="Failure occured while sending to Afab";
  public static final String ORDER_CONFIRMATION_KEY="Order confirmation";
  public static final String MANUAL="Manual";
  public static final String AUTOMATIC="Automatic";
  public static final String EXTERNAL_ORDER_ID="External order id";
  public static final Long RETRY_LIMIT=2l;
  public static final String PROCESSED="PROCESSED";
  public static final String DELAS_ERROR_MSG="Delas response not received";
  public static final String RETRY_LIMIT_EXCEEDS="Retry limit exceeded";
  public static final List<StatusState> ELIGIBLE_STATUS=List.of(StatusState.FACTORY_ORDER_CONFIRMED,StatusState.AMENDMENT_CONFIRMED,StatusState.CONFIG_CHANGED,StatusState.DELIVERY_DATE_CHANGED, StatusState.VEHICLE_IN_PRODUCTION, StatusState.PRODUCTION_COMPLETED,StatusState.VEHICLE_DISPATCHED, StatusState.INVOICE_SENT);
  public static final List<StatusState> FAILED_STATUS=List.of(StatusState.AMENDMENT_DECLINED,StatusState.WORKBOX, StatusState.FACTORY_ORDER_NOT_CONFIRMED);
  public static final List<String> ELIGIBLE_STATUSES=List.of(StatusState.FACTORY_ORDER_CONFIRMED.toString(),StatusState.AMENDMENT_CONFIRMED.toString(),StatusState.CONFIG_CHANGED.toString(),StatusState.DELIVERY_DATE_CHANGED.toString(), StatusState.VEHICLE_IN_PRODUCTION.toString(), StatusState.PRODUCTION_COMPLETED.toString(),StatusState.VEHICLE_DISPATCHED.toString(), StatusState.INVOICE_SENT.toString());
  public static final List<StatusState> ELIGIBLE_STATUS_FOR_DEFAULTS=List.of(StatusState.FACTORY_ORDER_CONFIRMED,StatusState.CONFIG_CHANGED);
  public static final List<StatusState> INITIAL_ELIGIBLE_STATUS_1=List.of(StatusState.FACTORY_ORDER_CONFIRMED,StatusState.AMENDMENT_CONFIRMED,StatusState.CONFIG_CHANGED,StatusState.DELIVERY_DATE_CHANGED);
  public static final List<StatusState> FINAL_ELIGIBLE_STATUS_1= List.of(StatusState.VEHICLE_IN_PRODUCTION, StatusState.PRODUCTION_COMPLETED,StatusState.VEHICLE_DISPATCHED,StatusState.INVOICE_SENT);
  public static final List<StatusState> INITIAL_ELIGIBLE_STATUS_2=List.of(StatusState.VEHICLE_IN_PRODUCTION);
  public static final List<StatusState> FINAL_ELIGIBLE_STATUS_2=List.of(StatusState.PRODUCTION_COMPLETED,StatusState.VEHICLE_DISPATCHED,StatusState.INVOICE_SENT);
  public static final List<StatusState> INITIAL_ELIGIBLE_STATUS_3=List.of(StatusState.PRODUCTION_COMPLETED);
  public static final List<StatusState> FINAL_ELIGIBLE_STATUS_3=List.of(StatusState.VEHICLE_DISPATCHED,StatusState.INVOICE_SENT);
  public static final List<StatusState> INITIAL_ELIGIBLE_STATUS_4=List.of(StatusState.VEHICLE_DISPATCHED);
  public static final List<StatusState> FINAL_ELIGIBLE_STATUS_4=List.of(StatusState.INVOICE_SENT);
  public static final String BUSINESS_PROCESS_ID_KEY="Business-Process-Id";
  public static final String BUSINESS_PROCESS_ID_VALUE="MERCEDES_BENZ_AG";
  public static final String CALLING_PROCESS_ID_KEY="Calling-Process-ID";
  public static final String AUTH_TOKEN_KEY="X-Auth-Token";
  public static final String PAYLOAD_VERSION="2";
  public static final String ORDER_CONFIRMATION="OR_orderConfirmation";
  public static final String PDF_EXTENSION=".PDF";
  public static final String GERMAN_LOCALE="de-DE";
  public static final String DOC_TYPE="80";
  public static final String PERCENTAGE_SEVEN_D="%07d";
  public static final String PERCENTAGE_FOUR_D="%04d";
  
  public static final String DELIVERY_COSTS="Delivery Costs";
  public static final Set<StatusState> DEFAULT_REQUEST_SENT_STATUSES = Set.of(
	        StatusState.DELIVERY_DATE_CHANGED,
	        StatusState.AMENDMENT_CONFIRMED,
	        StatusState.VEHICLE_IN_PRODUCTION,
	        StatusState.PRODUCTION_COMPLETED,
	        StatusState.VEHICLE_DISPATCHED,
	        StatusState.INVOICE_SENT
	    );
  public static final String MDD_INTERNAL_UK_DATA_EXPORT = "mdd_internal_uk_data_export";
  public static final String MDD_EXTERNAL_UK_DATA_EXPORT = "mdd_external_uk_data_export";
  public static final String VALID_FROM = "validFromDate";
  public static final String VALID_TO = "validToDate";
  public static final String EXCEPTION_TYPE_1="Type1";
  public static final String EXCEPTION_TYPE_2="Type2";
  public static final String EXCEPTION_TYPE_3="Type3";
}

