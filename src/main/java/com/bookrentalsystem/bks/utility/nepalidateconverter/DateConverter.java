package com.bookrentalsystem.bks.utility.nepalidateconverter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;

@Component
@Slf4j
public class DateConverter {
    static final String DEFAULT_FORMAT = "yyyyMMdd";
    private String format = "-";

    private char separator;

    public DateConverter() {
        this(DEFAULT_FORMAT);
    }

    /**
     * @param format date format
     */
    private DateConverter(String format) {
        this(format, Character.MIN_VALUE);
    }

    private DateConverter(String format, char separator) {
        this.format = format;
        this.separator = separator;
        if (!format.equals(DEFAULT_FORMAT)) {
            throw new RuntimeException(
                    "Nepali date to Gregorian Date converter only supports "
                            + DEFAULT_FORMAT);
        }
    }

    /**
     * Converts Gregorian date to Bikram Sambat date
     *
     * @param adDate english date format string "yyyy-MM-dd"
     * @return Bikram Sambat date - String type yyyy-MM-dd. There would be 1 digit month and day of month.
     */
    public String convertAdToBs(String adDate) {
        String[] adDateParts = adDate.split("-");
        LocalDate inputAdDate = LocalDate.parse(adDate);
        LocalDate lookupNearestAdDate = null;
        int equivalentNepaliYear = Lookup.lookupNepaliYearStart;
        Byte[] monthDay = null;

        for (int i = 0; i < Lookup.adEquivalentDatesForNewNepaliYear.size(); i++) {
            String[] adEquivalentDateForNewNepaliYear = Lookup.adEquivalentDatesForNewNepaliYear.get(i).split("-");
            if (adEquivalentDateForNewNepaliYear[2].equals(adDateParts[0])) {
                DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
                lookupNearestAdDate = LocalDate.parse(Lookup.adEquivalentDatesForNewNepaliYear.get(i), formatter1);
                monthDay = Lookup.numberOfDaysInNepaliMonth.get(i + Lookup.lookupNepaliYearStart);
                equivalentNepaliYear += i;
                if (inputAdDate.isBefore(lookupNearestAdDate)) {
                    if (i == 0) {
                        throw new RuntimeException("Date supplied before supported date.");
                    }
                    lookupNearestAdDate = LocalDate.parse(Lookup.adEquivalentDatesForNewNepaliYear.get(i - 1), formatter1);
                    equivalentNepaliYear -= 1;
                    monthDay = Lookup.numberOfDaysInNepaliMonth.get(i + Lookup.lookupNepaliYearStart - 1);
                }
            }
        }
        assert lookupNearestAdDate != null;
        //Positive day difference
        long difference = ChronoUnit.DAYS.between(lookupNearestAdDate, inputAdDate);

        int nepMonth = 0;
        int nepDay = 1;
        int daysInMonth;
        while (difference != 0) {
            if (difference >= 0) {
                //number of days in  Nepali months
                daysInMonth = monthDay[nepMonth];
                nepDay++;
                if (nepDay > daysInMonth) {
                    nepMonth++;
                    nepDay = 1;
                }
                if (nepMonth >= 12) {
                    equivalentNepaliYear++;
                    nepMonth = 0;
                }
                difference--;
            }
        }
//month index is initialised as 0 so increasing by 1
        nepMonth += 1;
        String nepMonthString,nepDayString;
        if(nepMonth<10)
            nepMonthString = "0"+String.valueOf(nepMonth);
        else
            nepMonthString = String.valueOf(nepMonth);
        if(nepDay<10)
            nepDayString = "0"+String.valueOf(nepDay);
        else
            nepDayString = String.valueOf(nepDay);

        return equivalentNepaliYear + "-" + nepMonthString + "-" + nepDayString;
    }

    /**
     * Example
     * @return
     */
    public String getCurrentNepaliDate(){
        return convertAdToBs(LocalDate.now().toString());
    }

    /**
     * Converts nepali bikram sambat date to Gregorian date
     *
     * @param nepaliMonth      nepali date month
     * @param nepaliDayOfMonth nepali date day of month
     * @param nepaliYear       index to look number of days in month
     * @return english date
     */
    public Date convertBsToAd(int nepaliMonth, int nepaliDayOfMonth,
                              int nepaliYear) {
        // number of days
        // passed
        // since
        // start of year
        // 1 is decreased as year start day has already included
        int numberOfDaysPassed = nepaliDayOfMonth - 1;
        for (int i = 0; i <= nepaliMonth - 2; i++) {
            numberOfDaysPassed += Lookup.numberOfDaysInNepaliMonth.get(nepaliYear)[i];
        }
        // From look up table we need to find corresponding english date
        // for
        // nepali new year
        // we need to add number of days passed from new year to english
        // date
        // which will find
        // corresponding english date
        // we need what starts
        // where...
        String dateFormat = "dd-MMM-yyyy";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                dateFormat);
        sdf.setLenient(false);
        Calendar c1 = Calendar.getInstance();
        try {
            c1.setTime(sdf.parse(Lookup.adEquivalentDatesForNewNepaliYear.get(getLookupIndex(nepaliYear))));
        } catch (ParseException e) {
            log.error("error", e);
        }
        c1.add(Calendar.DATE, numberOfDaysPassed);
        return c1.getTime();
    }

    /**
     * gets array lookup index in lookup datastructure
     *
     * @param bsYear nepali year
     * @return index where year is
     */
    public int getLookupIndex(int bsYear) {
        log.debug("lookup index {} ", (bsYear - Lookup.lookupNepaliYearStart));
        return bsYear - Lookup.lookupNepaliYearStart;
    }

    /**
     * Convert Bs to Devnagari
     * @param date
     * @return
     */
    public String convertBSToDevnagari(String date) {
        char[] array = date.toCharArray();
        String nepaliDate = "";
        for (int i = 0; i < array.length; i++) {
            switch (array[i]) {
                case '0':
                    nepaliDate += '०';
                    break;
                case '1':
                    nepaliDate += '१';
                    break;
                case '2':
                    nepaliDate += '२';
                    break;
                case '3':
                    nepaliDate += '३';
                    break;
                case '4':
                    nepaliDate += '४';
                    break;
                case '5':
                    nepaliDate += '५';
                    break;
                case '6':
                    nepaliDate += '६';
                    break;
                case '7':
                    nepaliDate += '७';
                    break;
                case '8':
                    nepaliDate += '८';
                    break;
                case '9':
                    nepaliDate += '९';
                    break;
                case '-':
                    nepaliDate += '/';
                    break;
                default:
                    nepaliDate += array[i];

            }
        }
        return nepaliDate;
    }

    /**
     * Convert Devnagari to English
     * @param date
     * @return
     */
    public String convertDevnagariToEnglishDate(String date) {
        char[] array = date.toCharArray();
        String nepaliDate = "";
        for (int i = 0; i < array.length; i++) {
            switch (array[i]) {
                case '०':
                    nepaliDate += '0';
                    break;
                case '१':
                    nepaliDate += '1';
                    break;
                case '२':
                    nepaliDate += '2';
                    break;
                case '३':
                    nepaliDate += '3';
                    break;
                case '४':
                    nepaliDate += '4';
                    break;
                case '५':
                    nepaliDate += '5';
                    break;
                case '६':
                    nepaliDate += '6';
                    break;
                case '७':
                    nepaliDate += '7';
                    break;
                case '८':
                    nepaliDate += '8';
                    break;
                case '९':
                    nepaliDate += '9';
                    break;
                case '/':
                    nepaliDate += '-';
                    break;
                default:
                    nepaliDate += array[i];

            }
        }
        return nepaliDate;
    }



}
