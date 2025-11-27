package io.lacak.kobexindoreportingservice.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.lacak.kobexindoreportingservice.config.prop.LacakProperties;
import io.lacak.kobexindoreportingservice.constant.EndpointLacak;
import io.lacak.kobexindoreportingservice.model.dto.LatLonDto;
import io.lacak.kobexindoreportingservice.model.dto.StateDto;
import io.lacak.kobexindoreportingservice.model.dto.TrackerDto;
import io.lacak.kobexindoreportingservice.model.dto.ZoneDto;
import io.lacak.kobexindoreportingservice.model.request.ZoneUpdateRequest;
import io.lacak.kobexindoreportingservice.model.response.LacakResponse;
import io.lacak.kobexindoreportingservice.model.response.ZonePointResponse;
import io.lacak.kobexindoreportingservice.service.LacakService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
@RequiredArgsConstructor
@Slf4j
public class LacakServiceImpl implements LacakService {
    private static final String READ_VALUE_ERROR_MESSAGE = "READ_VALUE_ERROR: {}";
    private static final String JSON_PARSING_ERROR_MESSAGE = "JSON_PARSING_ERROR: {}";
    private final ObjectMapper objectMapper;
    private final OkHttpClient httpClient;
    private final LacakProperties lacakProperties;
    private final Long TAG_ID_PIT = 1550L;
    private final String PIT = "PIT";

    @Override
    public LacakResponse<ZoneDto> getZoneList(Long tagId) {
        Map<String, Object> request = new HashMap<>();
        request.put("hash", lacakProperties.getHash());
        request.put("tag_ids", Arrays.asList(tagId));
        try {
            String url = lacakProperties.getEndPoint().concat(EndpointLacak.ZONE_LIST);
            return executeAsync(url, HttpMethod.POST, request).thenApply(response -> {
                if (response != null) {
                    try {
                        ResponseBody responseBody = response.body();
                        return objectMapper.readValue(responseBody.string(),
                            new TypeReference<LacakResponse<ZoneDto>>() {
                            });
                    } catch (IOException e) {
                        log.error(READ_VALUE_ERROR_MESSAGE, e);
                    }
                }
                return null;
            }).get();
        } catch (JsonProcessingException e) {
            log.error(JSON_PARSING_ERROR_MESSAGE, e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    @Override
    public LacakResponse<ZonePointResponse> getZonePoint(Long zoneId) {
        Map<String, Object> request = new HashMap<>();
        request.put("hash", lacakProperties.getHash());
        request.put("zone_id", zoneId);
        try {
            String url = lacakProperties.getEndPoint().concat(EndpointLacak.ZONE_POINT);
            return executeAsync(url, HttpMethod.POST, request).thenApply(response -> {
                if (response != null) {
                    try {
                        ResponseBody responseBody = response.body();
                        return objectMapper.readValue(responseBody.string(),
                            new TypeReference<LacakResponse<ZonePointResponse>>() {
                            });
                    } catch (IOException e) {
                        log.error(READ_VALUE_ERROR_MESSAGE, e);
                    }
                }
                return null;
            }).get();
        } catch (JsonProcessingException e) {
            log.error(JSON_PARSING_ERROR_MESSAGE, e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    @Override
    public Map<String,Boolean> updateGeofenceZone() {
        List<ZoneDto> zoneResponseList = this.getZoneList(TAG_ID_PIT).getList();
        Map<String,Boolean> updateResults = new HashMap<>();
        for (ZoneDto dto : zoneResponseList) {
            if (dto.getLabel().contains(PIT)) {
                Integer trackerId = splitDeviceId(dto.getLabel());
                try {
                    Map<Integer, StateDto> state = getStateList(Arrays.asList(trackerId));
                    if (state != null) {
                        ZoneUpdateRequest zoneUpdateRequest = new ZoneUpdateRequest();
                        LatLonDto latLonDto = new LatLonDto();
                        latLonDto.setLat(state.get(trackerId).getGps().getLocation().getLat());
                        latLonDto.setLng(state.get(trackerId).getGps().getLocation().getLng());

                        dto.setCenter(latLonDto);
                        dto.setRadius(20);
                        zoneUpdateRequest.setZone(dto);
                        zoneUpdateRequest.setHash(lacakProperties.getHash());
                        zoneUpdate(zoneUpdateRequest);
                    }
                    updateResults.put(dto.getLabel(), true);
                } catch (Exception e) {
                    updateResults.put(dto.getLabel(), false);
                    log.error("Device {} cannot get state! With error {}",trackerId,e.getMessage());
                }
            }
        }

        return updateResults;
    }

    @Override
    public LacakResponse zoneUpdate(ZoneUpdateRequest request) {
        try {
            String url = lacakProperties.getEndPoint().concat(EndpointLacak.ZONE_UPDATE);
            return executeAsync(url, HttpMethod.POST, request).thenApply(response -> {
                if (response != null) {
                    try {
                        ResponseBody responseBody = response.body();
                        return objectMapper.readValue(responseBody.string(), LacakResponse.class);
                    } catch (IOException e) {
                        log.error(READ_VALUE_ERROR_MESSAGE, e);
                    }
                }
                return null;
            }).get();
        } catch (JsonProcessingException e) {
            log.error(JSON_PARSING_ERROR_MESSAGE, e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    @Override
    public LacakResponse<TrackerDto> getTrackerList() {
        Map<String, Object> request = new HashMap<>();
        request.put("hash", lacakProperties.getHash());

        try {
            String url = lacakProperties.getEndPoint().concat(EndpointLacak.GET_TRACKER);
            return executeAsync(url, HttpMethod.POST, request).thenApply(response -> {
                if (response != null) {
                    try {
                        ResponseBody responseBody = response.body();
                        return objectMapper.readValue(responseBody.string(),
                            new TypeReference<LacakResponse<TrackerDto>>() {
                            });
                    } catch (IOException e) {
                        log.error(READ_VALUE_ERROR_MESSAGE, e);
                    }
                }
                return null;
            }).get();
        } catch (JsonProcessingException e) {
            log.error(JSON_PARSING_ERROR_MESSAGE, e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    @Override
    public Map<Integer, StateDto> getStateList(List<Integer> trackerId) {
        Map<String, Object> request = new HashMap<>();
        request.put("hash", lacakProperties.getHash());
        request.put("trackers", trackerId);

        try {
            String url = lacakProperties.getEndPoint().concat(EndpointLacak.GET_STATE);
            return executeAsync(url, HttpMethod.POST, request).thenApply(response -> {
                if (response != null) {
                    try {
                        ResponseBody responseBody = response.body();
                        LacakResponse<StateDto> getStateDto =
                            objectMapper.readValue(responseBody.string(),
                                new TypeReference<LacakResponse<StateDto>>() {
                                });
                        return getStateDto.getStates();
                    } catch (IOException e) {
                        log.error(READ_VALUE_ERROR_MESSAGE, e);
                    }
                }
                return null;
            }).get();
        } catch (JsonProcessingException e) {
            log.error(JSON_PARSING_ERROR_MESSAGE, e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    private Integer splitDeviceId(String label) {
        String[] splited = label.split("\\s+");
        return Integer.valueOf(splited[2]);
    }

    protected CompletableFuture<Response> executeAsync(String url, HttpMethod method, Object body)
        throws JsonProcessingException {
        Request request = createRequest(url, method, body);
        CompletableFuture<Response> completableFuture = new CompletableFuture<>();
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                completableFuture.completeExceptionally(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (response.isSuccessful()) {
                    completableFuture.complete(response);
                    return;
                }
                log.error(response.message());
                response.close();
                completableFuture.complete(response);
            }

        });
        return completableFuture;
    }

    private Request createRequest(String url, HttpMethod method, Object body)
        throws JsonProcessingException {
        Request.Builder requestBuilder = new Request.Builder();
        requestBuilder.url(url);
        RequestBody requestBody = null;
        if (body != null) {
            String json = objectMapper.writeValueAsString(body);
            requestBody = RequestBody.create(json, MediaType.parse("application/json"));
        }
        if (body == null && method.equals(HttpMethod.POST)) {
            requestBody = RequestBody.create("{}", MediaType.parse("application/json"));
        }
        requestBuilder.method(method.toString(), requestBody);
        return requestBuilder.build();
    }
}
