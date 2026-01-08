package onoark.javaagent.server.rootmocks.entity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.google.gson.Gson;

import onoark.javaagent.bootstrap.jsonschema.JsonSchemaParser;
import onoark.javaagent.mock.entity.HtMockMemoryMap;
import onoark.javaagent.mock.entity.HtMockMemoryObj;
import onoark.javaagent.mock.entity.InstrumentationMockObj;
import onoark.javaagent.mock.entity.InstrumentationMockSchema;
import  onoark.javaagent.bootstrap.EnumManager;

public class HttpUtils {
    public static Response generateHttpRequest(Options options) {
        String url = options.getUrl();
        try {
            String inputLine;
            URL obj = new URL(url);
            HttpURLConnection con = (HttpURLConnection)obj.openConnection();
            con.setRequestMethod(options.getMethod());
            for (Map.Entry<String, String> entry : options.getHeaders().entrySet()) {
                con.setRequestProperty(entry.getKey(), entry.getValue());
            }
            if (options.getData() != null) {
                con.setDoOutput(true);
                con.getOutputStream().write(options.getData().getBytes());
            }
            int responseCode = con.getResponseCode();
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuffer response = new StringBuffer();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            return new Response(response.toString(), responseCode, con.getHeaderFields());
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static HtMockMemoryMap generateMockMapForMemoryStore(List<MockArrPayload> mockArr) throws Exception {
        HtMockMemoryMap htMockMemoryMap = new HtMockMemoryMap();
        JsonSchemaParser jsonSchemaParser = new JsonSchemaParser();
        Gson gson = new Gson();
        List<MockArrPayload> sortedMockArr = mockArr.stream().sorted(Comparator.comparingLong(mock -> Long.parseLong(mock.getTimestamp()))).collect(Collectors.toList());
        for (MockArrPayload mock2 : sortedMockArr) {
            String instrumentationName = mock2.getInstrumentationName().toLowerCase();
            String submoduleName = mock2.getSubmoduleName().toLowerCase();
            InstrumentationMockObj instrumentationMockObj = new InstrumentationMockObj();
            instrumentationMockObj.setFunctionType(EnumManager.FunctionTypeEnum.valueOf(mock2.getFunctionType()));
            instrumentationMockObj.setMockVersion(mock2.getMockVersion());
            instrumentationMockObj.setInputMeta(mock2.getInputMeta());
            instrumentationMockObj.setReadableInput(jsonSchemaParser.generateObjectFromJsonSchema(gson.toJson(mock2.getReadableInput())));
            instrumentationMockObj.setProcessedInput(jsonSchemaParser.generateObjectFromJsonSchema(gson.toJson(mock2.getProcessedInput())));
            instrumentationMockObj.setSimilarityObj(jsonSchemaParser.generateObjectFromJsonSchema(gson.toJson(mock2.getSimilarityObj())));
            instrumentationMockObj.setProcessedInputSchema(mock2.getProcessedInputSchema());
            instrumentationMockObj.setErr(jsonSchemaParser.generateObjectFromJsonSchema(gson.toJson(mock2.getErr())));
            instrumentationMockObj.setOutputMeta(mock2.getOutputMeta());
            instrumentationMockObj.setReadableOutput(jsonSchemaParser.generateObjectFromJsonSchema(gson.toJson(mock2.getReadableOutput())));
            instrumentationMockObj.setRealOutput(jsonSchemaParser.generateObjectFromJsonSchema(gson.toJson(mock2.getRealOutput())));
            instrumentationMockObj.setProcessedOutputSchema(mock2.getProcessedOutputSchema());
            instrumentationMockObj.setSyncCallbackError(jsonSchemaParser.generateObjectFromJsonSchema(gson.toJson(mock2.getSyncCallbackError())));
            instrumentationMockObj.setSyncCallbackRetVal(jsonSchemaParser.generateObjectFromJsonSchema(gson.toJson(mock2.getSyncCallbackRetVal())));
            instrumentationMockObj.setOutputStatus(mock2.getOutputStatus());
            InstrumentationMockSchema instrumentationMockSchema = new InstrumentationMockSchema();
            instrumentationMockSchema.setMockType(mock2.getMockType());
            instrumentationMockSchema.setFunctionType(EnumManager.FunctionTypeEnum.valueOf(mock2.getFunctionType()));
            instrumentationMockSchema.setMockVersion(mock2.getMockVersion());
            instrumentationMockSchema.setInputMeta(mock2.getInputMeta());
            instrumentationMockSchema.setReadableInput(mock2.getReadableInput());
            instrumentationMockSchema.setProcessedInput(mock2.getProcessedInput());
            instrumentationMockSchema.setSimilarityObj(mock2.getSimilarityObj());
            instrumentationMockSchema.setProcessedInputSchema(mock2.getProcessedInputSchema());
            instrumentationMockSchema.setErr(mock2.getErr());
            instrumentationMockSchema.setOutputMeta(mock2.getOutputMeta());
            instrumentationMockSchema.setReadableOutput(mock2.getReadableOutput());
            instrumentationMockSchema.setRealOutput(mock2.getRealOutput());
            instrumentationMockSchema.setProcessedOutputSchema(mock2.getProcessedOutputSchema());
            instrumentationMockSchema.setSyncCallbackError(mock2.getSyncCallbackError());
            instrumentationMockSchema.setSyncCallbackRetVal(mock2.getSyncCallbackRetVal());
            instrumentationMockSchema.setOutputStatus(mock2.getOutputStatus());
            HtMockMemoryObj htMockMemoryObj = new HtMockMemoryObj();
            htMockMemoryObj.setId(mock2.getId());
            htMockMemoryObj.setTimestamp(Long.parseLong(mock2.getTimestamp()));
            htMockMemoryObj.setInputSchemaHash(mock2.getInputSchemaHash());
            htMockMemoryObj.setInputValueHash(mock2.getInputValueHash());
            htMockMemoryObj.setOutputValueHash(mock2.getOutputValueHash());
            htMockMemoryObj.setOutputSchemaHash(mock2.getOutputSchemaHash());
            htMockMemoryObj.setMockObj(instrumentationMockObj);
            htMockMemoryObj.setMockSchema(instrumentationMockSchema);
            Map submoduleNameMap = htMockMemoryMap.getHtMockMemoryMap().computeIfAbsent(instrumentationName, k -> new HashMap());
            List htMockMemoryObjList = (List) submoduleNameMap.computeIfAbsent(submoduleName, k -> new ArrayList());
            htMockMemoryObjList.add(htMockMemoryObj);
        }
        return htMockMemoryMap;
    }
}

