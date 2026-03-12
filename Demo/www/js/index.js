/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

// Wait for the deviceready event before using any of Cordova's device APIs.
// See https://cordova.apache.org/docs/en/latest/cordova/events/events.html#deviceready
document.addEventListener('deviceready', onDeviceReady, false);

function onDeviceReady() {
    // Cordova is now initialized. Have fun!
    console.log('Running cordova-' + cordova.platformId + '@' + cordova.version);
    //document.getElementById('deviceready').classList.add('ready');

    document.getElementById("bt_init").addEventListener("click", init);
    document.getElementById("bt_set_power").addEventListener("click", setOutputPower);
	document.getElementById("bt_get_power").addEventListener("click", getOutputPower);
    document.getElementById("bt_read").addEventListener("click", read);
    document.getElementById("bt_write").addEventListener("click", write);
    //
    document.getElementById("bt_start_inventory").addEventListener("click", startInventory);
    document.getElementById("bt_stop_inventory").addEventListener("click", stopInventory);


}


/**
 * Write Tag
 */
function write() {
	showInfo("writeTag");
    RfidPlugin.writeTag(
        {
           epc:"3131313131313131",
		   btMemBank:1,
		   btWordAdd:2,
		   btWordCnt:8,
		   btAryPassWord:hexToBytes("31323334"),
		   btAryData:hexToBytes("3131313131313131")
        }
        , function (suc) {
            console.log("====function suc====" + suc);
			showInfo("====function suc====" + suc);
        }, function (err) {
            console.log("====function err====" + err);
			showInfo("====function err====" + err);
        });
}

/**
 * read Tag
 */
function read() {
	showInfo("readTag");
    RfidPlugin.readTag(
        {
		   epc:"3131313131313131",
		   btMemBank:1,
		   btWordAdd:2,
		   btWordCnt:8,
		   btAryPassWord:hexToBytes("31323334")
		
        }
        , function (suc) {
            console.log("====function suc====" + suc); 
			showInfo("====function suc====" + suc);
        }, function (err) {
            console.log("====function err====" + err);
			showInfo("====function err====" + err);
        });
}

/**
 * set power
 */
function setOutputPower() {
	showInfo("setOutputPower");
    RfidPlugin.setOutputPower(
        {
            power: 18//dBm，range 0~33
        }
        , function (suc) {
            console.log("====function suc====" + suc);
			showInfo("====function suc====" + suc);
        }, function (err) {
            console.log("====function err====" + err);
			showInfo("====function err====" + err);
        });
}

/**
 * get power
 */
function getOutputPower() {
	showInfo("getOutputPower");
    RfidPlugin.getOutputPower(
        {
        }
        , function (suc) {
            console.log("====function suc====" + suc);
			showInfo("====function suc====" + suc);
        }, function (err) {
            console.log("====function err====" + err);
			showInfo("====function err====" + err);
        });
}

/**
 * init 
 */
function init() {
	showInfo("init");
    RfidPlugin.init(
        {
        }
        , function (suc) {
            console.log("====function suc====" + suc);
			showInfo("====function suc====" + suc);
        }, function (err) {
            console.log("====function err====" + err);
			showInfo("====function err====" + err);
        });
}

/**
 * start Inventory
 */
function startInventory() {
	showInfo("startInventory");
    RfidPlugin.startInventory(
        {
        }
        , function (suc) {
            console.log("====function suc====" + suc);
			showInfo("====function suc====" + suc);
        }, function (err) {
            console.log("====function err====" + err);
			showInfo("====function err====" + err);
        });
}

/**
 * stop Inventory
 */
function stopInventory() {
	showInfo("stopInventory");
    RfidPlugin.stopInventory(
        {
        }
        , function (suc) {
            console.log("====function suc====" + suc);
			showInfo("====function suc====" + suc);
        }, function (err) {
            console.log("====function err====" + err);
			showInfo("====function err====" + err);
        });
}



function showInfo(msg){
	if(msg){
		document.getElementById("info").innerHTML=msg;
	}
}

// Convert a byte array to a hex string
function bytesToHex(bytes) {
    for (var hex = [], i = 0; i < bytes.length; i++) {
        hex.push((bytes[i] >>> 4).toString(16));
        hex.push((bytes[i] & 0xF).toString(16));
    }
    return hex.join("");
}

function stringToBytes(str){
  return hexToBytes(stringToHex(str));
}

// Convert a ASCII string to a hex string
function stringToHex(str) {
    return str.split("").map(function(c) {
        return ("0" + c.charCodeAt(0).toString(16)).slice(-2);
    }).join("");
}

function hexToBytes(hex) {
    for (var bytes = [], c = 0; c < hex.length; c += 2)
    bytes.push(parseInt(hex.substr(c, 2), 16));
    return bytes;
}

// Convert a hex string to a ASCII string
function hexToString(hexStr) {
    var hex = hexStr.toString();//force conversion
    var str = '';
    for (var i = 0; i < hex.length; i += 2)
        str += String.fromCharCode(parseInt(hex.substr(i, 2), 16));
    return str;
}
