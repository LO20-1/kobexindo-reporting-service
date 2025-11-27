package io.lacak.kobexindoreportingservice.util;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Slf4j
public class GsheetIntegrationUtil {
    public static void insertToLastCell(List<List<Object>> valueList, String firstCell,
        String spreadsheetId) throws GeneralSecurityException, IOException {
        // Build a new authorized API client service.
        NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();

        Sheets service = new Sheets.Builder(HTTP_TRANSPORT, GoogleApiUtil.JSON_FACTORY,
            GoogleApiUtil.getCredentials(HTTP_TRANSPORT)).setApplicationName(
            GoogleApiUtil.APPLICATION_NAME).build();

        ValueRange valueRange = new ValueRange();
        valueRange.setValues(valueList);

        service.spreadsheets().values().update(spreadsheetId, firstCell, valueRange)
            .setValueInputOption("RAW").execute();
    }
}
