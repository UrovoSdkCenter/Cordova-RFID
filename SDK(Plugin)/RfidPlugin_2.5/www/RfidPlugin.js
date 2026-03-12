var exec = require('cordova/exec');

exports.init = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'init', [arg0]);
};

exports.release = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'release', [arg0]);
};
exports.startInventory = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'startInventory', [arg0]);
};
exports.stopInventory = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'stopInventory', [arg0]);
};
exports.disConnect = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'disConnect', [arg0]);
};
exports.isConnected = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'isConnected', [arg0]);
};
exports.readTag = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'readTag', [arg0]);
};
exports.readDataByTid = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'readDataByTid', [arg0]);
};
exports.inventorySingle = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'inventorySingle', [arg0]);
};
exports.writeTag = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'writeTag', [arg0]);
};
exports.writeTagByTid = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'writeTagByTid', [arg0]);
};
exports.WriteEPC = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'WriteEPC', [arg0]);
};
exports.killTag = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'killTag', [arg0]);
};
exports.killbyTID = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'killbyTID', [arg0]);
};
exports.lockTag = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'lockTag', [arg0]);
};
exports.lockbyTID = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'lockbyTID', [arg0]);
};
exports.setQueryMode = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'setQueryMode', [arg0]);
};
exports.getQueryMode = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getQueryMode', [arg0]);
};
exports.getFirmwareVersion = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getFirmwareVersion', [arg0]);
};
exports.setOutputPower = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'setOutputPower', [arg0]);
};
exports.getOutputPower = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getOutputPower', [arg0]);
};
exports.setFrequencyRegion = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'setFrequencyRegion', [arg0]);
};
exports.getFrequencyRegion = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getFrequencyRegion', [arg0]);
};
exports.addMask = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'addMask', [arg0]);
};
exports.clearMask = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'clearMask', [arg0]);
};
exports.getModuleFirmware = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getModuleFirmware', [arg0]);
};
exports.setScanInterval = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'setScanInterval', [arg0]);
};
exports.getScanInterval = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getScanInterval', [arg0]);
};
exports.startRead = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'startRead', [arg0]);
};
exports.scanRfid = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'scanRfid', [arg0]);
};
exports.setInventoryParameter = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'setInventoryParameter', [arg0]);
};
exports.getDeviceId = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getDeviceId', [arg0]);
};
exports.setCustomRegion = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'setCustomRegion', [arg0]);
};
exports.getCustomRegion = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getCustomRegion', [arg0]);
};
exports.setProfile = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'setProfile', [arg0]);
};
exports.setRange = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'setRange', [arg0]);
};
exports.getRange = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getRange', [arg0]);
};
exports.getReaderType = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getReaderType', [arg0]);
};
exports.getReaderTemperature = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'getReaderTemperature', [arg0]);
};
exports.iso180006BInventory = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'iso180006BInventory', [arg0]);
};
exports.iso180006BLockTag = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'iso180006BLockTag', [arg0]);
};
exports.iso180006BQueryLockTag = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'iso180006BQueryLockTag', [arg0]);
};
exports.iso180006BReadTag = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'iso180006BReadTag', [arg0]);
};
exports.iso180006BWriteTag = function (arg0, success, error) {
    exec(success, error, 'RfidPlugin', 'iso180006BWriteTag', [arg0]);
};

