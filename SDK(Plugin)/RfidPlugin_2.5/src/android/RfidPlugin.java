package com.urovo.plugin.rfid;

import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.reflect.TypeToken;
import com.ubx.usdk.USDKManager;
import com.ubx.usdk.bean.CustomRegionBean;
import com.ubx.usdk.bean.RfidParameter;
import com.ubx.usdk.bean.Tag6B;
import com.ubx.usdk.rfid.RfidManager;
import com.ubx.usdk.rfid.aidl.IRfidCallback;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaInterface;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CordovaWebView;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * This class echoes a string called from JavaScript.
 */
public class RfidPlugin extends CordovaPlugin {

    private static final String TAG = RfidPlugin.class.getSimpleName();
    private static final String ERR_CODE = "args error";
    private USDKManager usdkManager;
    private RfidManager rfidManager;
    private CallbackContext callBackKeep;


    private static Gson gsonMap = new GsonBuilder().registerTypeAdapter(new TypeToken<HashMap<String, Object>>() {
    }.getType(), new JsonDeserializer<HashMap<String, Object>>() {
        @Override
        public HashMap<String, Object> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {

            HashMap<String, Object> treeMap = new HashMap<>();
            JsonObject jsonObject = json.getAsJsonObject();
            Set<Map.Entry<String, JsonElement>> entrySet = jsonObject.entrySet();
            for (Map.Entry<String, JsonElement> entry : entrySet) {
                Object ot = entry.getValue();
                if (ot instanceof JsonPrimitive) {
                    treeMap.put(entry.getKey(), ((JsonPrimitive) ot).getAsString());
                } else {
                    treeMap.put(entry.getKey(), ot);
                }
            }
            return treeMap;
        }
    }).create();

    private final IRfidCallback rfidCallback = new IRfidCallback() {
        @Override
        public void onInventoryTag(String EPC, String TID, String strRSSI) {
            log("onInventoryTag epc:" + EPC);
            HashMap<String, String> map = new HashMap<String, String>();
            map.put("EPC", EPC);
            map.put("TID", TID);
            map.put("RSSI", strRSSI);
            callbackSucKeep(getRes("onInventoryTag", new Gson().toJson(map)));
        }

        @Override
        public void onInventoryTagEnd() {
            log("onInventoryTagEnd");
            callbackSucKeep(getRes("onInventoryTagEnd", ""));
        }
    };

    @Override
    public void initialize(CordovaInterface cordova, CordovaWebView webView) {
        super.initialize(cordova, webView);
        log(TAG + " initialize");
        usdkManager = USDKManager.getInstance();
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        log(TAG + " onDestroy");
        release();
    }

    @Override
    public boolean execute(String method, JSONArray array, CallbackContext callback) throws JSONException {
        HashMap<String, Object> args = new HashMap<String, Object>();
        if (array != null && array.length() > 0) {
            log("args:" + array);
            String req = array.getString(0);
            log("parse req String:" + req);
            Type type = new TypeToken<HashMap<String, Object>>() {
            }.getType();
            args = gsonMap.fromJson(req, type);
            //
            for (Map.Entry<String, Object> next : args.entrySet()) {
                log("iterator>> key:" + next.getKey() + "==" + next.getValue());
            }

        } else {
            log("args is empty");
        }
        //
        if (method.equals("init")) {
            init(callback);
            return true;
        } else if (method.equals("release")) {
            release();
            return true;
        }
        // rfidManager inited or not
        if (!checkInit(callback)) {
            return true;
        }
        //
        if (method.equals("startInventory")) {
            startInventory(args, callback);
        } else if (method.equals("stopInventory")) {
            stopInventory(callback);
        } else if (method.equals("disConnect")) {
            disConnect();
        } else if (method.equals("isConnected")) {
            isConnected(callback);
        } else if (method.equals("readTag")) {
            readTag(args, callback);
        } else if (method.equals("readDataByTid")) {
            readDataByTid(args, callback);
        } else if (method.equals("inventorySingle")) {
            inventorySingle(callback);
        } else if (method.equals("writeTag")) {
            writeTag(args, callback);
        } else if (method.equals("writeTagByTid")) {
            writeTagByTid(args, callback);
        } else if (method.equals("WriteEPC")) {
            WriteEPC(args, callback);
        } else if (method.equals("killTag")) {
            killTag(args, callback);
        } else if (method.equals("killbyTID")) {
            killbyTID(args, callback);
        } else if (method.equals("lockTag")) {
            lockTag(args, callback);
        } else if (method.equals("lockbyTID")) {
            lockbyTID(args, callback);
        } else if (method.equals("setQueryMode")) {
            setQueryMode(args);
        } else if (method.equals("getQueryMode")) {
            getQueryMode(callback);
        } else if (method.equals("getFirmwareVersion")) {
            getFirmwareVersion(callback);
        } else if (method.equals("setOutputPower")) {
            setOutputPower(args, callback);
        } else if (method.equals("getOutputPower")) {
            getOutputPower(callback);
        } else if (method.equals("setFrequencyRegion")) {
            setFrequencyRegion(args, callback);
        } else if (method.equals("getFrequencyRegion")) {
            getFrequencyRegion(callback);
        } else if (method.equals("addMask")) {
            addMask(args, callback);
        } else if (method.equals("clearMask")) {
            clearMask();
        } else if (method.equals("getModuleFirmware")) {
            getModuleFirmware(callback);
        } else if (method.equals("setScanInterval")) {
            setScanInterval(args, callback);
        } else if (method.equals("getScanInterval")) {
            getScanInterval(callback);
        } else if (method.equals("startRead")) {
            startRead();
        } else if (method.equals("scanRfid")) {
            scanRfid();
        } else if (method.equals("setInventoryParameter")) {
            setInventoryParameter(args);
        } else if (method.equals("getDeviceId")) {
            getDeviceId(callback);
        } else if (method.equals("setCustomRegion")) {
            setCustomRegion(args, callback);
        } else if (method.equals("getCustomRegion")) {
            getCustomRegion(callback);
        } else if (method.equals("setProfile")) {
            setProfile(args, callback);
        } else if (method.equals("setRange")) {
            setRange(args, callback);
        } else if (method.equals("getRange")) {
            getRange(callback);
        } else if (method.equals("getReaderType")) {
            getReaderType(callback);
        } else if (method.equals("getReaderTemperature")) {
            getReaderTemperature(callback);
        } else if (method.equals("iso180006BInventory")) {
            iso180006BInventory(callback);
        } else if (method.equals("iso180006BLockTag")) {
            iso180006BLockTag(args, callback);
        } else if (method.equals("iso180006BQueryLockTag")) {
            iso180006BQueryLockTag(args, callback);
        } else if (method.equals("iso180006BReadTag")) {
            iso180006BReadTag(args, callback);
        } else if (method.equals("iso180006BWriteTag")) {
            iso180006BWriteTag(args, callback);
        } else {
            callback.error(method + " not implement.");
            return false;
        }
        return true;
    }

    private void killbyTID(HashMap<String, Object> call, CallbackContext result) {
        Integer tidlen = getInt(call.get("tidlen"));
        String tid = getString(call.get("tid"));
        String btAryPassWord = getString(call.get("btAryPassWord"));
        if (tidlen == null) {
            result.error(ERR_CODE);
            return;
        }
        int ret = rfidManager.killTagByTid(tidlen.byteValue(), tid, btAryPassWord);
        result.success(ret);
    }

    private void lockbyTID(HashMap<String, Object> call, CallbackContext result) {
        Integer tidlen = getInt(call.get("tidlen"));
        String tid = getString(call.get("tid"));
        Integer btMemBank = getInt(call.get("btMemBank"));
        Integer btLockType = getInt(call.get("btLockType"));
        String btAryPassWord = getString(call.get("btAryPassWord"));
        if (tidlen == null || btMemBank == null || btLockType == null) {
            result.error(ERR_CODE);
            return;
        }
        int ret = rfidManager.lockbyTID(tidlen.byteValue(), tid, btMemBank.byteValue(), btLockType.byteValue(), btAryPassWord);
        result.success(ret);
    }

    private void disConnect() {
        rfidManager.disConnect();
    }

    private void isConnected(CallbackContext result) {
        boolean ret = rfidManager.isConnected();
        result.success(String.valueOf(ret));
    }

    private void readTag(HashMap<String, Object> call, CallbackContext result) {
        String epc = (String) call.get("epc");
        String btAryPassWord = getString(call.get("btAryPassWord"));
        Integer btMemBank = getInt(call.get("btMemBank"));
        Integer btWordAdd = getInt(call.get("btWordAdd"));
        Integer btWordCnt = getInt(call.get("btWordCnt"));
        if (btMemBank == null || btWordAdd == null || btWordCnt == null) {
            result.success(ERR_CODE);
            return;
        }
        String ret = rfidManager.readTag(epc, btMemBank.byteValue(), btWordAdd.byteValue(), btWordCnt.byteValue(), btAryPassWord);
        result.success(ret);
    }

    private void readDataByTid(HashMap<String, Object> call, CallbackContext result) {
        String tidStr = (String) call.get("tidStr");
        Integer mem = getInt(call.get("mem"));
        Integer wordPtr = getInt(call.get("wordPtr"));
        Integer num = getInt(call.get("num"));
        String password = (String) call.get("password");
        if (mem == null || wordPtr == null || num == null) {
            result.success(ERR_CODE);
            return;
        }
        String ret = rfidManager.readDataByTid(tidStr, mem.byteValue(), wordPtr.byteValue(), num.byteValue(), password);
        result.success(ret);
    }

    private void inventorySingle(CallbackContext result) {
        callBackKeep = result;
        //
        int ret = rfidManager.inventorySingle();
//        result.success(getRes("inventorySingle", ret));
        callbackSucKeep(getRes("inventorySingle", ret));
    }

    private void writeTag(HashMap<String, Object> call, CallbackContext result) {
        String epc = (String) call.get("epc");
        String btAryPassWord = getString(call.get("btAryPassWord"));
        Integer btMemBank = getInt(call.get("btMemBank"));
        Integer btWordAdd = getInt(call.get("btWordAdd"));
        Integer btWordCnt = getInt(call.get("btWordCnt"));
        String btAryData = getString(call.get("btAryData"));
        if (btMemBank == null || btWordAdd == null || btWordCnt == null) {
            result.success(ERR_CODE);
            return;
        }
        int ret = rfidManager.writeTag(epc, btAryPassWord, btMemBank, btWordAdd, btAryData);
        result.success(ret);
    }

    private void writeTagByTid(HashMap<String, Object> call, CallbackContext result) {
        String tidStr = (String) call.get("tidStr");
        Integer mem = getInt(call.get("mem"));
        Integer wordPtr = getInt(call.get("wordPtr"));
        String password = getString(call.get("password"));
        String data = (String) call.get("data");
        if (mem == null || wordPtr == null) {
            result.success(ERR_CODE);
            return;
        }
        int ret = rfidManager.writeTagByTid(tidStr, mem.byteValue(), wordPtr.byteValue(), password, data);
        result.success(ret);
    }

    private void WriteEPC(HashMap<String, Object> call, CallbackContext result) {
        Integer epcLen = getInt(call.get("epcLen"));
        String epc = getString(call.get("epc"));
        String password = getString(call.get("password"));
        if (epcLen == null) {
            result.success(ERR_CODE);
            return;
        }
        int ret = rfidManager.writeEpc(epcLen, epc, password);
        result.success(ret);
    }

    private void killTag(HashMap<String, Object> call, CallbackContext result) {
        String epc = (String) call.get("epc");
        String btAryPassWord = getString(call.get("btAryPassWord"));
        int ret = rfidManager.killTag(epc, btAryPassWord);
        result.success(ret);
    }

    private void lockTag(HashMap<String, Object> call, CallbackContext result) {
        String epc = (String) call.get("epc");
        String btAryPassWord = getString(call.get("btAryPassWord"));
        Integer btMemBank = getInt(call.get("btMemBank"));
        Integer btLockType = getInt(call.get("btLockType"));
        if (btMemBank == null || btLockType == null) {
            result.success(ERR_CODE);
            return;
        }
        int ret = rfidManager.lockTag(epc, btAryPassWord, btMemBank.byteValue(), btLockType.byteValue());
        result.success(ret);
    }

    private void setQueryMode(HashMap<String, Object> call) {
        Integer mode = getInt(call.get("mode"));
        if (mode == null) {
            return;
        }
        rfidManager.setQueryMode(mode);
    }

    private void getQueryMode(CallbackContext result) {
        int ret = rfidManager.getQueryMode();
        result.success(ret);
    }

    private void getFirmwareVersion(CallbackContext result) {
        String ret = rfidManager.getFirmwareVersion();
        result.success(ret);
    }

    private void setOutputPower(HashMap<String, Object> call, CallbackContext result) {
        Integer power = getInt(call.get("power"));
        if (power == null) {
            result.success(ERR_CODE);
            return;
        }
        int ret = rfidManager.setOutputPower(power.byteValue());
        result.success(ret);
    }


    private void getOutputPower(CallbackContext result) {
        int ret = rfidManager.getOutputPower();
        result.success(ret);
    }

    private void setFrequencyRegion(HashMap<String, Object> call, CallbackContext result) {
        Integer btRegion = getInt(call.get("btRegion"));
        Integer btStartRegion = getInt(call.get("btStartRegion"));
        Integer btEndRegion = getInt(call.get("btEndRegion"));
        if (btRegion == null || btStartRegion == null || btEndRegion == null) {
            result.success(ERR_CODE);
            return;
        }
        int ret = rfidManager.setFrequencyRegion(btRegion.byteValue(), btStartRegion.byteValue(), btEndRegion.byteValue());
        result.success(ret);
    }

    private void getFrequencyRegion(CallbackContext result) {
        String ret = rfidManager.getModuleFirmware();
        result.success(ret);
    }

    private void addMask(HashMap<String, Object> call, CallbackContext result) {
        Integer mem = getInt(call.get("mem"));
        Integer startAddress = getInt(call.get("startAddress"));
        Integer len = getInt(call.get("len"));
        String data = (String) call.get("data");
        int addMask = rfidManager.addMask(mem == null ? 0 : mem, startAddress == null ? 0 : startAddress, len == null ? 0 : len, data);
        result.success(addMask);
    }

    private void clearMask() {
        rfidManager.clearMask();
    }

    private void getModuleFirmware(CallbackContext result) {
        String ret = rfidManager.getModuleFirmware();
        result.success(ret);
    }

    private void setScanInterval(HashMap<String, Object> call, CallbackContext result) {
        Integer arg = getInt(call.get("interval"));
        int ret = rfidManager.setScanInterval(arg == null ? 10 : arg);
        result.success(ret);
    }

    private void getScanInterval(CallbackContext result) {
        int ret = rfidManager.getScanInterval();
        result.success(ret);
    }

    private void startRead() {
        rfidManager.startRead();
    }

    private void scanRfid() {
        rfidManager.scanRfid();
    }

    private void setInventoryParameter(HashMap<String, Object> call) {
        String params = (String) call.get("params");
        RfidParameter rfidParameter = new Gson().fromJson(params, RfidParameter.class);
        if (rfidParameter == null) {
            return;
        }
        rfidManager.setInventoryParameter(rfidParameter);
    }

    private void getDeviceId(CallbackContext result) {
        String ret = rfidManager.getDeviceId();
        result.success(ret);
    }

    private void setCustomRegion(HashMap<String, Object> call, CallbackContext result) {
        Integer flags = getInt(call.get("flags"));
        Integer freSpace = getInt(call.get("freSpace"));
        Integer freNum = getInt(call.get("freNum"));
        Integer startFre = getInt(call.get("startFre"));

        int ret = rfidManager.setCustomRegion((byte) (flags == null ? 0 : flags), freSpace == null ? 0 : freSpace, freNum == null ? 0 : freNum, startFre == null ? 0 : startFre);
        result.success(ret);
    }

    private void getCustomRegion(CallbackContext result) {
        CustomRegionBean customRegion = rfidManager.getCustomRegion();
        result.success(new Gson().toJson(customRegion));
    }

    private void setProfile(HashMap<String, Object> call, CallbackContext result) {
        Integer arg = getInt(call.get("param"));
        if (arg == null) {
            result.success(ERR_CODE);
            return;
        }
        int ret = rfidManager.setProfile(arg.byteValue());
        result.success(ret);
    }

    private void setRange(HashMap<String, Object> call, CallbackContext result) {
        Integer range = getInt(call.get("range"));
        if (range == null) {
            result.success(ERR_CODE);
            return;
        }
        int ret = rfidManager.setRange(range);
        result.success(ret);
    }

    private void getRange(CallbackContext result) {
        int ret = rfidManager.getRange();
        result.success(ret);
    }

    private void getReaderType(CallbackContext result) {
        int ret = rfidManager.getReaderType();
        result.success(ret);
    }

    private void getReaderTemperature(CallbackContext result) {
        String ret = rfidManager.getReaderTemperature();
        result.success(ret);
    }

    private void iso180006BInventory(CallbackContext result) {
        callBackKeep = result;
        //
        ArrayList<Tag6B> arrayList = rfidManager.iso180006BInventory();
        result.success(getRes("iso180006BInventory", arrayList));
//        callbackSucKeep(getRes("iso180006BInventory", arrayList));
    }

    private void iso180006BLockTag(HashMap<String, Object> call, CallbackContext result) {
        String btAryUID = getString(call.get("btAryUID"));
        Integer btWordAdd = getInt(call.get("btWordAdd"));
        int ret = rfidManager.iso180006BLockTag(btAryUID, (byte) (btWordAdd == null ? 0 : btWordAdd));
        result.success(ret);
    }

    private void iso180006BQueryLockTag(HashMap<String, Object> call, CallbackContext result) {
        String btAryUID = getString(call.get("btAryUID"));
        Integer btWordAdd = getInt(call.get("btWordAdd"));
        Integer lockState = getInt(call.get("lockState"));
        int ret = rfidManager.iso180006BQueryLockTag(btAryUID, (btWordAdd == null ? 0 : btWordAdd), (lockState == null ? 0 : lockState));
        result.success(ret);
    }

    private void iso180006BReadTag(HashMap<String, Object> call, CallbackContext result) {
        String btAryUID = getString(call.get("btAryUID"));
        Integer btWordAdd = getInt(call.get("btWordAdd"));
        Integer btWordCnt = getInt(call.get("btWordCnt"));
        String ret = rfidManager.iso180006BReadTag(btAryUID, (btWordAdd == null ? 0 : btWordAdd), (btWordCnt == null ? 0 : btWordCnt));
        result.success(ret);
    }

    private void iso180006BWriteTag(HashMap<String, Object> call, CallbackContext result) {
        String btAryUID = getString(call.get("btAryUID"));
        Integer btWordAdd = getInt(call.get("btWordAdd"));
        Integer btWordCnt = getInt(call.get("btWordCnt"));
        String btAryBuffer = getString(call.get("btAryBuffer"));
        int ret = rfidManager.iso180006BWriteTag(btAryUID, (byte) (btWordAdd == null ? 0 : btWordAdd), (byte) (btWordCnt == null ? 0 : btWordCnt), btAryBuffer);
        result.success(ret);
    }

    private void stopInventory(CallbackContext result) {
        rfidManager.unregisterCallback(rfidCallback);
        int stopInventory = rfidManager.stopInventory();
        callBackKeep = null;
        result.success(stopInventory);
    }

    /**
     * check if inited or not
     *
     * @param result
     * @return
     */
    private boolean checkInit(CallbackContext result) {
        if (rfidManager == null) {
            Log.d(TAG, "rfidManager == null");
            result.error("RFIDManager was not inited");
            return false;
        }
        return true;
    }

    private void startInventory(HashMap<String, Object> call, CallbackContext result) {
        Integer session = getInt(call.get("session"));
        callBackKeep = result;
        rfidManager.registerCallback(rfidCallback);
        int startInventory = rfidManager.startInventory((byte) (session == null ? 0 : session));
//        result.success(getRes("startInventory", startInventory));
        callbackSucKeep(getRes("startInventory", startInventory));
    }

    private String getRes(String type, Object data) {
        ResData resData = new ResData(type, data);
        return new Gson().toJson(resData);
    }

    private void release() {
        if (usdkManager != null) {
            usdkManager.release();
        }
    }

    private void init(CallbackContext callback) {
        log("doInit");
        usdkManager.init(cordova.getActivity(), status -> {
            log("InitListener status:" + status);
            if (status) {
                rfidManager = usdkManager.getRfidManager();
            }
            int result = status ? 0 : -1;
            callback.success(result);
        });
    }

    private void callbackSucKeep(String result) {
        log("---------callbackSuc-----------\n" + result);
        if (callBackKeep != null) {
//            callBack.success(result);
            PluginResult pluginResult = new PluginResult(PluginResult.Status.OK, result);
            //
            pluginResult.setKeepCallback(true);
            //
            callBackKeep.sendPluginResult(pluginResult);
        }
    }

    /**
     * 返回byte[]
     *
     * @param object
     * @return
     */
    private byte[] getBytes(Object object) {
        if (object == null) {
            return new byte[0];
        }
        return new Gson().fromJson(String.valueOf(object), byte[].class);
    }

    /**
     * 返回int
     *
     * @param object
     * @return
     */
    private Integer getInt(Object object) {
        if (object == null) {
            return null;
        }
        return Integer.valueOf((String) object);
    }

    /**
     * 返回String
     *
     * @param object
     * @return
     */
    private String getString(Object object) {
        if (object == null) {
            return null;
        }
        return String.valueOf(object);
    }

    private void log(String s) {
        Log.d(TAG, ">> " + s);
    }

    static class ResData {

        public ResData(String type, Object data) {
            this.type = type;
            this.data = data;
        }

        private String type;
        private Object data;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Object getData() {
            return data;
        }

        public void setData(Object data) {
            this.data = data;
        }

        @Override
        public String toString() {
            return "ResData{" + "type='" + type + '\'' + ", data=" + data + '}';
        }
    }
}
