package com.mercedesbenz.om.common.export.util;

import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import static com.mercedesbenz.om.common.util.OmConstants.BAUMUSTER;
import static com.mercedesbenz.om.common.util.OmConstants.PORTFOLIO_MODEL_NAME;
import static com.mercedesbenz.om.common.util.OmConstants.NST;
import static com.mercedesbenz.om.common.util.OmConstants.BASE_VEHICLE_DISCOUNT;
import static com.mercedesbenz.om.common.util.OmConstants.TOTAL_VEHICLE_PRICE;
import static com.mercedesbenz.om.common.util.OmConstants.TOTAL_EXTRA_PRICE;
import static com.mercedesbenz.om.common.util.OmConstants.TOTAL_VEHICLE_PLUS_EXTRAS;
import static com.mercedesbenz.om.common.util.OmConstants.STATUS;
import static com.mercedesbenz.om.common.util.OmConstants.ORDER_DATE;
import static com.mercedesbenz.om.common.util.OmConstants.COMMISSION_NUMBER;
import static com.mercedesbenz.om.common.util.OmConstants.CHANGEABILITY_DATE;
import static com.mercedesbenz.om.common.util.OmConstants.CANCELLATION_DATE;
import static com.mercedesbenz.om.common.util.OmConstants.CALCULATED_COMPLETION;
import static com.mercedesbenz.om.common.util.OmConstants.CALCULATED_COMPLETION_MONTH;
import static com.mercedesbenz.om.common.util.OmConstants.INVOICE_DATE;
import static com.mercedesbenz.om.common.util.OmConstants.INVOICE_NUMBER;
import static com.mercedesbenz.om.common.util.OmConstants.REQUEST_DELIVERY_PERIOD;
import static com.mercedesbenz.om.common.util.OmConstants.LAST_MODIFIED;
import static com.mercedesbenz.om.common.util.OmConstants.STATUS_DESCRIPTION;
import static com.mercedesbenz.om.common.util.OmConstants.CODES;
import static com.mercedesbenz.om.common.util.OmConstants.INIT_ORDER_CONFIG;
import static com.mercedesbenz.om.common.util.OmConstants.ADDED_CODES;
import static com.mercedesbenz.om.common.util.OmConstants.ADDED_CODES_DESCRIPTION;
import static com.mercedesbenz.om.common.util.OmConstants.REMOVED_CODES;
import static com.mercedesbenz.om.common.util.OmConstants.REMOVED_CODES_DESCRIPTION;
import static com.mercedesbenz.om.common.util.OmConstants.COLOR_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.COLOR_DESCRIPTION;
import static com.mercedesbenz.om.common.util.OmConstants.DELTA_WEIGHT_KG;
import static com.mercedesbenz.om.common.util.OmConstants.TARGET_COUNTRY_CODE;
import static com.mercedesbenz.om.common.util.OmConstants.TARGET_COUNTRY_DESCRIPTION;
import static com.mercedesbenz.om.common.util.OmConstants.PRICING_COUNTRY;
import static com.mercedesbenz.om.common.util.OmConstants.PRICING_COUNTRY_DESCRIPTION;
import static com.mercedesbenz.om.common.util.OmConstants.BASE_VEHICLE_DISCOUNT_PERCENTAGE;
import static com.mercedesbenz.om.common.util.OmConstants.OPTION_DISCOUNT;
import static com.mercedesbenz.om.common.util.OmConstants.BASE_VEHICLE_PRICE;
import static com.mercedesbenz.om.common.util.OmConstants.TOTAL_OPTION_PRICE;
import static com.mercedesbenz.om.common.util.OmConstants.PAINT_PRICE;
import static com.mercedesbenz.om.common.util.OmConstants.BODYBUILDER_PRICE;
import static com.mercedesbenz.om.common.util.OmConstants.RETURN_COST;
import static com.mercedesbenz.om.common.util.OmConstants.TRANSPORTATION_COST;
import static com.mercedesbenz.om.common.util.OmConstants.TOTAL_OPTION_PRICE_DISCOUNT;
import static com.mercedesbenz.om.common.util.OmConstants.TOTAL_VEHICLE_PRICE_DISCOUNT;
import static com.mercedesbenz.om.common.util.OmConstants.FACTORY_TRANSPORTATION_COST;
import static com.mercedesbenz.om.common.util.OmConstants.FACTORY_ORDER_VALUE;
import static com.mercedesbenz.om.common.util.OmConstants.TOS;
import static com.mercedesbenz.om.common.util.OmConstants.DELIVERY_LOCATION;
import static com.mercedesbenz.om.common.util.OmConstants.PLANNED_DELIVERY_DATE;
import static com.mercedesbenz.om.common.util.OmConstants.PLANNED_DELIVERY_DATE_LEAD_TIME;
import static com.mercedesbenz.om.common.util.OmConstants.DELIVERY_DATE_QUOTA;
import static com.mercedesbenz.om.common.util.OmConstants.PLANT_ID;
import static com.mercedesbenz.om.common.util.OmConstants.PLANT_DESCRIPTION;
import static com.mercedesbenz.om.common.util.OmConstants.PRODUCTIONS_NR;
import static com.mercedesbenz.om.common.util.OmConstants.PRODUCTION_START;
import static com.mercedesbenz.om.common.util.OmConstants.PRODUCTION_COMPLETED;
import static com.mercedesbenz.om.common.util.OmConstants.VEHICLE_DISPATCHED;
import static com.mercedesbenz.om.common.util.OmConstants.PDI;
import static com.mercedesbenz.om.common.util.OmConstants.BANK_STATUS_FINAL;
import static com.mercedesbenz.om.common.util.OmConstants.REGISTRATION_CERTIFICATE;
import static com.mercedesbenz.om.common.util.OmConstants.REGISTRATION_CERTIFICATE_DISPATCH_DATE;
import static com.mercedesbenz.om.common.util.OmConstants.LEASING;
import static com.mercedesbenz.om.common.util.OmConstants.ERROR_MSG;
import static com.mercedesbenz.om.common.util.OmConstants.COMMENT;
import static com.mercedesbenz.om.common.util.OmConstants.BELEGNUMMER;
import static com.mercedesbenz.om.common.util.OmConstants.PLAN_CUSTOMER_HANDOVER;
import static com.mercedesbenz.om.common.util.OmConstants.IBIS_NUMBER;
import static com.mercedesbenz.om.common.util.OmConstants.ABH_PARTNER;
import static com.mercedesbenz.om.common.util.OmConstants.BUILDING_DATA;
import static com.mercedesbenz.om.common.util.OmConstants.STREET_DATA;
import static com.mercedesbenz.om.common.util.OmConstants.ZIP;
import static com.mercedesbenz.om.common.util.OmConstants.LOCATION_DATA;
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExportHeaderUtils {

  public static class MasterData {

    public static final List<String> INTERNAL_MASTER_PORTFOLIO_HEADERS = List.of(
        "ID",
        "Range",
        BAUMUSTER,
        NST,
        PORTFOLIO_MODEL_NAME,
        "Type-Restriction",
        "Base Vehicle Price non-disc.",
        "Base Vehicle Discount, %",
        BASE_VEHICLE_DISCOUNT,
        "Total Options Price non-disc.",
        "Option Discount, %",
        "Total Options Price disc.",
        TOTAL_VEHICLE_PRICE,
        TOTAL_VEHICLE_PRICE_DISCOUNT,
        TOTAL_EXTRA_PRICE,
        TOTAL_VEHICLE_PLUS_EXTRAS,
        "Delta Weight",
        "Standard Equipment",
        "Optional Equipment",
        "Mandatory Codes",
        "Invalid Codes",
        "Valid From",
        "Valid To",
        "Test Status",
        "Test Status performed for",
        STATUS);
    public static final List<String> EXTERNAL_MASTER_PORTFOLIO_HEADERS = List.of(
        "ID",
        "Range",
        BAUMUSTER,
        "NST",
        "Portfolio Model Name",
        "Type-Restriction",
        "Base Vehicle Price non-disc.",
        "Base Vehicle Discount, %",
        BASE_VEHICLE_DISCOUNT,
        "Total Options Price non-disc.",
        "Option Discount, %",
        "Total Options Price disc.",
        TOTAL_VEHICLE_PRICE,
        TOTAL_VEHICLE_PRICE_DISCOUNT,
        TOTAL_EXTRA_PRICE,
        TOTAL_VEHICLE_PLUS_EXTRAS,
        "Delta Weight",
        "Selected Equipment",
        "Optional Equipment",
        "Valid From",
        "Valid To",
        STATUS);

    public static final List<String> BWFPS_CSV_HEADERS = List.of(
        "Interne Technische Optionsnummer",
        "Interne Technische Optionsbezeichnung",
        "Herstellerbestellnummer",
        "Herstellerbezeichnung",
        "Listenpreis",
        "Leasingfaktor",
        "Zusätzliche Lieferzeiten der Technischen Optionen",
        "Eingabe des Bestellcodes, der bei der Bestellung dieser Position entfällt",
        "Keine Baubarkeisprüfung - Betrifft nur Fleettrack Lieferanten",
        "Lieferantenrückmeldung zu Mindestausstattung");

    public static final List<String> SALES_KPI_MONTHLY_REPORT_HEADERS = List.of(
        "Market",
        "Customer");
  }

  public static class SalesOrder {

    public static final List<String> CSV_HQ_INTERNAL_HEADERS = List.of(
    	ORDER_DATE,
        "Ext Order Number",
        COMMISSION_NUMBER,
        BAUMUSTER,
        "NST",
        "Portfolio Model Name",
        CHANGEABILITY_DATE,
        CANCELLATION_DATE,
        CALCULATED_COMPLETION,
        CALCULATED_COMPLETION_MONTH,
        INVOICE_DATE,
        INVOICE_NUMBER,
        REQUEST_DELIVERY_PERIOD,
        LAST_MODIFIED,
        STATUS,
        STATUS_DESCRIPTION,
        CODES,
        INIT_ORDER_CONFIG,
        ADDED_CODES,
        ADDED_CODES_DESCRIPTION,
        REMOVED_CODES,
        REMOVED_CODES_DESCRIPTION,
        COLOR_CODE,
        COLOR_DESCRIPTION,
        DELTA_WEIGHT_KG,
        TARGET_COUNTRY_CODE,
        TARGET_COUNTRY_DESCRIPTION,
        PRICING_COUNTRY,
        PRICING_COUNTRY_DESCRIPTION,
        BASE_VEHICLE_DISCOUNT_PERCENTAGE,
        OPTION_DISCOUNT,
        BASE_VEHICLE_PRICE,
        BASE_VEHICLE_DISCOUNT,
        TOTAL_OPTION_PRICE,
        PAINT_PRICE,
        BODYBUILDER_PRICE,
        RETURN_COST,
        TRANSPORTATION_COST,
        TOTAL_OPTION_PRICE_DISCOUNT,
        TOTAL_VEHICLE_PRICE,
        TOTAL_VEHICLE_PRICE_DISCOUNT,      
        FACTORY_ORDER_VALUE,
        FACTORY_TRANSPORTATION_COST,
        TOS,
        DELIVERY_LOCATION,
        "VIN",
        PLANNED_DELIVERY_DATE,
        PLANNED_DELIVERY_DATE_LEAD_TIME,
        DELIVERY_DATE_QUOTA,
        PLANT_ID,
        PLANT_DESCRIPTION,
        PRODUCTIONS_NR,
        PRODUCTION_START,
        PRODUCTION_COMPLETED,
        VEHICLE_DISPATCHED,
        PDI,
        BANK_STATUS_FINAL,
        REGISTRATION_CERTIFICATE,
        REGISTRATION_CERTIFICATE_DISPATCH_DATE,
        LEASING,
        ERROR_MSG,
        "Customer Comment",
        "Internal Comment",
        BELEGNUMMER,
        PLAN_CUSTOMER_HANDOVER,
        IBIS_NUMBER,
        ABH_PARTNER,
        BUILDING_DATA,
        STREET_DATA,
        ZIP,
        LOCATION_DATA);
    
    public static final List<String> CSV_UK_INTERNAL_HEADERS = List.of(
    		ORDER_DATE,
            "Ext Order Number",
            COMMISSION_NUMBER,
            BAUMUSTER,
            "NST",
            "Portfolio Model Name",
            CHANGEABILITY_DATE,
            CANCELLATION_DATE,
            CALCULATED_COMPLETION,
            CALCULATED_COMPLETION_MONTH,
            INVOICE_DATE,
            INVOICE_NUMBER,
            REQUEST_DELIVERY_PERIOD,
            LAST_MODIFIED,
            STATUS,
            STATUS_DESCRIPTION,
            CODES,
            INIT_ORDER_CONFIG,
            ADDED_CODES,
            ADDED_CODES_DESCRIPTION,
            REMOVED_CODES,
            REMOVED_CODES_DESCRIPTION,
            COLOR_CODE,
            COLOR_DESCRIPTION,
            DELTA_WEIGHT_KG,
            TARGET_COUNTRY_CODE,
            TARGET_COUNTRY_DESCRIPTION,
            PRICING_COUNTRY,
            PRICING_COUNTRY_DESCRIPTION,
            BASE_VEHICLE_DISCOUNT_PERCENTAGE,
            OPTION_DISCOUNT,
            BASE_VEHICLE_PRICE,
            BASE_VEHICLE_DISCOUNT,
            TOTAL_OPTION_PRICE,
            PAINT_PRICE,
            BODYBUILDER_PRICE,
            RETURN_COST,
            TRANSPORTATION_COST,
            TOTAL_OPTION_PRICE_DISCOUNT,
            TOTAL_VEHICLE_PRICE,
            TOTAL_VEHICLE_PRICE_DISCOUNT,
            TOTAL_EXTRA_PRICE,
            TOTAL_VEHICLE_PLUS_EXTRAS,      
            FACTORY_ORDER_VALUE,
            FACTORY_TRANSPORTATION_COST,
            TOS,
            DELIVERY_LOCATION,
            "VIN",
            PLANNED_DELIVERY_DATE,
            PLANNED_DELIVERY_DATE_LEAD_TIME,
            DELIVERY_DATE_QUOTA,
            PLANT_ID,
            PLANT_DESCRIPTION,
            PRODUCTIONS_NR,
            PRODUCTION_START,
            PRODUCTION_COMPLETED,
            VEHICLE_DISPATCHED,
            PDI,
            BANK_STATUS_FINAL,
            REGISTRATION_CERTIFICATE,
            REGISTRATION_CERTIFICATE_DISPATCH_DATE,
            LEASING,
            ERROR_MSG,
            "Customer Comment",
            "Internal Comment",
            BELEGNUMMER,
            PLAN_CUSTOMER_HANDOVER,
            IBIS_NUMBER,
            ABH_PARTNER,
            BUILDING_DATA,
            STREET_DATA,
            ZIP,
            LOCATION_DATA);
    
    public static final List<String> CSV_HQ_EXTERNAL_HEADERS = List.of(
    	ORDER_DATE,
        "Order Number",
        COMMISSION_NUMBER,
        BAUMUSTER,
        "NST",
        "Portfolio Model Name",
        "Template Name",
        CHANGEABILITY_DATE,
        CANCELLATION_DATE,
        CALCULATED_COMPLETION,
        CALCULATED_COMPLETION_MONTH,
        INVOICE_DATE,
        INVOICE_NUMBER,
        REQUEST_DELIVERY_PERIOD,
        LAST_MODIFIED,
        STATUS,
        STATUS_DESCRIPTION,
        CODES,
        INIT_ORDER_CONFIG,
        ADDED_CODES,
        ADDED_CODES_DESCRIPTION,
        REMOVED_CODES,
        REMOVED_CODES_DESCRIPTION,
        COLOR_CODE,
        COLOR_DESCRIPTION,
        DELTA_WEIGHT_KG,
        TARGET_COUNTRY_CODE,
        TARGET_COUNTRY_DESCRIPTION,
        PRICING_COUNTRY,
        PRICING_COUNTRY_DESCRIPTION,
        BASE_VEHICLE_DISCOUNT_PERCENTAGE,
        OPTION_DISCOUNT,
        BASE_VEHICLE_PRICE,
         BASE_VEHICLE_DISCOUNT,
         TOTAL_OPTION_PRICE,        
         PAINT_PRICE,
         BODYBUILDER_PRICE,
         RETURN_COST,
         TRANSPORTATION_COST,
         TOTAL_OPTION_PRICE_DISCOUNT,
        TOTAL_VEHICLE_PRICE,
        TOTAL_VEHICLE_PRICE_DISCOUNT,   
        FACTORY_TRANSPORTATION_COST,
        FACTORY_ORDER_VALUE,                
        TOS,
        DELIVERY_LOCATION,
        "VIN",
        PLANNED_DELIVERY_DATE,
        PLANNED_DELIVERY_DATE_LEAD_TIME,
        DELIVERY_DATE_QUOTA,
        PLANT_ID,
        PLANT_DESCRIPTION,
        PRODUCTIONS_NR,
        PRODUCTION_START,
        PRODUCTION_COMPLETED,
        VEHICLE_DISPATCHED,
        PDI,
        BANK_STATUS_FINAL,
        REGISTRATION_CERTIFICATE,
        REGISTRATION_CERTIFICATE_DISPATCH_DATE,
        LEASING,
        ERROR_MSG,
        COMMENT,
        BELEGNUMMER,
        PLAN_CUSTOMER_HANDOVER,
        IBIS_NUMBER,
        ABH_PARTNER,
        BUILDING_DATA,
        STREET_DATA,
        ZIP,
        LOCATION_DATA
    );

    public static final List<String> CSV_UK_EXTERNAL_HEADERS = List.of(
    		ORDER_DATE,
            "Order Number",
            COMMISSION_NUMBER,
            BAUMUSTER,
            "NST",
            "Portfolio Model Name",
            "Template Name",
            CHANGEABILITY_DATE,
            CANCELLATION_DATE,
            CALCULATED_COMPLETION,
            CALCULATED_COMPLETION_MONTH,
            INVOICE_DATE,
            INVOICE_NUMBER,
            REQUEST_DELIVERY_PERIOD,
            LAST_MODIFIED,
            STATUS,
            STATUS_DESCRIPTION,
            CODES,
            INIT_ORDER_CONFIG,
            ADDED_CODES,
            ADDED_CODES_DESCRIPTION,
            REMOVED_CODES,
            REMOVED_CODES_DESCRIPTION,
            COLOR_CODE,
            COLOR_DESCRIPTION,
            DELTA_WEIGHT_KG,
            TARGET_COUNTRY_CODE,
            TARGET_COUNTRY_DESCRIPTION,
            PRICING_COUNTRY,
            PRICING_COUNTRY_DESCRIPTION,
            BASE_VEHICLE_DISCOUNT_PERCENTAGE,
            OPTION_DISCOUNT,
            BASE_VEHICLE_PRICE,
            BASE_VEHICLE_DISCOUNT,
            TOTAL_OPTION_PRICE ,        
            PAINT_PRICE,
            BODYBUILDER_PRICE,
            RETURN_COST,
            TRANSPORTATION_COST,
            TOTAL_OPTION_PRICE_DISCOUNT,
            TOTAL_VEHICLE_PRICE,
            TOTAL_VEHICLE_PRICE_DISCOUNT,
            TOTAL_EXTRA_PRICE,
            TOTAL_VEHICLE_PLUS_EXTRAS,   
            FACTORY_TRANSPORTATION_COST,
            FACTORY_ORDER_VALUE,                
            TOS,
            DELIVERY_LOCATION,
            "VIN",
            PLANNED_DELIVERY_DATE,
            PLANNED_DELIVERY_DATE_LEAD_TIME,
            DELIVERY_DATE_QUOTA,
            PLANT_ID,
            PLANT_DESCRIPTION,
            PRODUCTIONS_NR,
            PRODUCTION_START,
            PRODUCTION_COMPLETED,
            VEHICLE_DISPATCHED,
            PDI,
            BANK_STATUS_FINAL,
            REGISTRATION_CERTIFICATE,
            REGISTRATION_CERTIFICATE_DISPATCH_DATE,
            LEASING,
            ERROR_MSG,
            COMMENT,
            BELEGNUMMER,
            PLAN_CUSTOMER_HANDOVER,
            IBIS_NUMBER,
            ABH_PARTNER,
            BUILDING_DATA,
            STREET_DATA,
            ZIP,
            LOCATION_DATA
        );
    
    public static final List<String> XLSX_INTERNAL_LEASING_FAKTOR_HEADERS = List.of(
    	STATUS,
        "Bedarfsnummer",
        "Neue Bestellnummer",
        "MB - Auftragsnummer",
        "Liefertermin",
        "Rückrüstung_Rückführung",
        "IBIS - Nummer",
        "Datum Eingang",
        "Werksabgabepreis inkl.ABH aus SAP",
        "Rabattfähig Listenpreis",
        "Kaufpreis AFAB / GO",
        "Überführungskosten AFAB / GO",
        "Kontrolle Summe der Positionen",
        "LF = 2 Nicht nachlassfähiger Umfang",
        "Bestelljahr",
        "Typ",
        "Laufleistung",
        "LL gesamt",
        "Laufzeit Monate",
        "Rate €",
        "Nettopreis",
        "Leasfaktor",
        "Faktor"
    );

    public static final List<String> INTERNAL_ORDER_CARLIST_HEADERS = List.of(
        "ANR",
        "Bestelldatum",
        "Bedarfs-Nr.",
        "Typ",
        "Lack",
        "Bw-Logo komplett",
        "Feuerlöscher 2 kg",
        "Heckschriftzug (bw-fuhrpark)",
        "Keine Beklebung",
        "Beschaffung und Einlegen von Sommerrädern Sprinter",
        "Postleitzahl"
    );

    public static final List<String> SALES_KPI_COMPLETE_REPORT_HEADERS = List.of(
        "order_year",
        "order_month",
        "status",
        "status_description",
        "market",
        "customer",
        "target_country",
        "count");
  }

  public static final List<String> DELIVERY_PLAN_HEADERS = List.of(
      "Month",
      "Vehicle Class",
      "Vehicle Body",
      BAUMUSTER,
      "NST",
      "Portfolio Model Name",
      "Holding period",
      TOTAL_VEHICLE_PRICE_DISCOUNT,
      "Color",
      "Monthly Planned Volumes",
      "Monthly PDI"
  );
}
