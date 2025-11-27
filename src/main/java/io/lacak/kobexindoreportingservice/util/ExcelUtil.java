package io.lacak.kobexindoreportingservice.util;

import java.util.List;

import io.lacak.kobexindoreportingservice.model.ReportDto;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportDailyResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportDetailResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportIntervalResponse;
import io.lacak.kobexindoreportingservice.model.response.ExcaReportSumaryResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtil {

    private static void writeHeader(String[] headers, XSSFSheet sheet){
        Row row = sheet.createRow(0);
        Cell cell = null;
        
        for(int i=0; i<headers.length; i++){
            cell = row.createCell(i);
            cell.setCellValue(headers[i]);
        }
    }

    private static void writeReportData(List<ReportDto> reports, XSSFSheet sheet, CellStyle cellStyle){
        int rowCount = 1;

        for(ReportDto report: reports){
            Row row = sheet.createRow(rowCount++);

            Cell cell = row.createCell(0);
            cell.setCellValue(report.getDeviceName());

            cell = row.createCell(1);
            cell.setCellValue(report.getDate());

            cell = row.createCell(2);
            cell.setCellValue(report.getTime());

            cell = row.createCell(3);
            cell.setCellValue(Double.valueOf(report.getPayload()));

            cell = row.createCell(4);
            cell.setCellValue(report.getLoadingTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(5);
            cell.setCellValue(report.getLoadedTravelTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(6);
            cell.setCellValue(report.getLoadedStopTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(7);
            cell.setCellValue(Double.valueOf(report.getMaxLoadedSpeed()));

            cell = row.createCell(8);
            cell.setCellValue(Double.valueOf(report.getAverageLoadedSpeed()));

            cell = row.createCell(9);
            cell.setCellValue(Double.valueOf(report.getLoadedDistance()));

            cell = row.createCell(10);
            cell.setCellValue(report.getDumpingTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(11);
            cell.setCellValue(report.getTimeEndDump());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(12);
            cell.setCellValue(report.getEmptyTravelTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(13);
            cell.setCellValue(report.getEmptyStopTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(14);
            cell.setCellValue(report.getEmptyStopTimeEngineOff());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(15);
            cell.setCellValue(Double.valueOf(report.getMaxEmptySpeed()));

            cell = row.createCell(16);
            cell.setCellValue(Double.valueOf(report.getAverageEmptySpeed()));

            cell = row.createCell(17);
            cell.setCellValue(Double.valueOf(report.getEmptyDistance()));
            
            cell = row.createCell(18);
            cell.setCellValue(report.getTotalTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(19);
            cell.setCellValue(Double.valueOf(report.getTotalDistance()));
        }
    }

    private static void writeExcaReportDetailData(List<ExcaReportDetailResponse> reports, XSSFSheet sheet, CellStyle cellStyle){
        int rowCount = 1;

        for(ExcaReportDetailResponse report: reports){
            Row row = sheet.createRow(rowCount++);

            Cell cell = row.createCell(0);
            cell.setCellValue(report.getUnitNumber());

            cell = row.createCell(1);
            cell.setCellValue(report.getDate());

            cell = row.createCell(2);
            cell.setCellValue(report.getTotalEngineHour());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(3);
            cell.setCellValue(report.getInMovementDuration());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(4);
            cell.setCellValue(report.getInMovementPercentage());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(5);
            cell.setCellValue(report.getIdlingDuration());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(6);
            cell.setCellValue(report.getIdlingPercentage());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(7);
            cell.setCellValue(report.getEngineStartTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(8);
            cell.setCellValue(report.getEngineStartLocation());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(9);
            cell.setCellValue(report.getEngineStopTime());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(10);
            cell.setCellValue(report.getEngineStopLocation());
            cell.setCellStyle(cellStyle);
        }
    }
    private static void writeExcaReportDailyData(List<ExcaReportDailyResponse> reports, XSSFSheet sheet, CellStyle cellStyle){
        int rowCount = 1;

        for(ExcaReportDailyResponse report: reports){
            Row row = sheet.createRow(rowCount++);

            Cell cell = row.createCell(0);
            cell.setCellValue(report.getUnitNumber());

            cell = row.createCell(1);
            cell.setCellValue(report.getDate());

            cell = row.createCell(2);
            cell.setCellValue(report.getTotalEngineHour());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(3);
            cell.setCellValue(report.getInMovementDuration());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(4);
            cell.setCellValue(report.getInMovementPercentage());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(5);
            cell.setCellValue(report.getIdlingDuration());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(6);
            cell.setCellValue(report.getIdlingPercentage());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(7);
            cell.setCellValue(report.getAverageInterval());
            cell.setCellStyle(cellStyle);
        }
    }

    public static XSSFWorkbook exportReport(String[] headers, List<ReportDto> reports){
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("raw");
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setDataFormat((short) 21);

        writeHeader(headers,sheet);
        writeReportData(reports,sheet,cellStyle);

        return workbook;
    }
    public static XSSFWorkbook exportExcaReportDetail(String[] headers, List<ExcaReportDetailResponse> reports){
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("raw");
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setDataFormat((short) 21);

        writeHeader(headers,sheet);
        writeExcaReportDetailData(reports,sheet,cellStyle);

        return workbook;
    }
    public static XSSFWorkbook exportExcaReportDaily(String[] headers, List<ExcaReportDailyResponse> reports){
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("raw");
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setDataFormat((short) 21);

        writeHeader(headers,sheet);
        writeExcaReportDailyData(reports,sheet,cellStyle);

        return workbook;
    }

    private ExcelUtil(){}

    public static XSSFWorkbook exportExcaReportSumary(String[] headers, List<ExcaReportSumaryResponse> reports) {
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("raw");
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setDataFormat((short) 21);

        writeHeader(headers,sheet);
        writeExcaReportSumaryData(reports,sheet,cellStyle);

        return workbook;
    }

    private static void writeExcaReportSumaryData(List<ExcaReportSumaryResponse> reports, XSSFSheet sheet, CellStyle cellStyle) {
        int rowCount = 1;

        for(ExcaReportSumaryResponse report: reports){
            Row row = sheet.createRow(rowCount++);

            Cell cell = row.createCell(0);
            cell.setCellValue(report.getUnitNumber());

            cell = row.createCell(1);
            cell.setCellValue(report.getTotalEngineHour());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(2);
            cell.setCellValue(report.getInMovement());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(3);
            cell.setCellValue(report.getIdling());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(4);
            cell.setCellValue(report.getAverageInterval());
            cell.setCellStyle(cellStyle);

            cell = row.createCell(5);
            cell.setCellValue(report.getIntervals());
        }
    }

    public static XSSFWorkbook exportExcaReportInterval(String[] headers, List<ExcaReportIntervalResponse> reports) {
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("raw");
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setDataFormat((short) 21);

        writeHeader(headers,sheet);
        writeExcaReportIntervalData(reports,sheet,cellStyle);

        return workbook;
    }

    private static void writeExcaReportIntervalData(List<ExcaReportIntervalResponse> reports, XSSFSheet sheet, CellStyle cellStyle) {
        int rowCount = 1;

        for(ExcaReportIntervalResponse report: reports){
            Row row = sheet.createRow(rowCount++);

            Cell cell = row.createCell(0);
            cell.setCellValue(report.getUnitNumber());

            cell = row.createCell(1);
            cell.setCellValue(report.getDate());

            cell = row.createCell(2);
            cell.setCellValue(report.getStart());

            cell = row.createCell(3);
            cell.setCellValue(report.getEnd());

            cell = row.createCell(4);
            cell.setCellValue(report.getStatus());

            cell = row.createCell(5);
            cell.setCellValue(report.getDuration());
        }
    }
}
