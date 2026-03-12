# UROVO RFID Cordova Plugin 2.5

Cordova plugin for UROVO UHF RFID SDK 2.5, providing ultra-high frequency RFID tag read/write functionality.

## Platform Support

- Android

## Features

- **Tag Inventory**: EPC-C1G2 (ISO 18000-6C) protocol tag inventory
- **Tag Read/Write**: Read and write data in EPC/TID/USER/Reserved areas
- **Single Tag Operations**: Single tag inventory, read, and write
- **TID Operations**: TID-based read/write, kill, and lock operations
- **Tag Management**: Advanced operations like Kill and Lock
- **Parameter Configuration**: Power, frequency, session, query mode, etc.
- **Filtering**: Support for tag data mask filtering
- **ISO 18000-6B**: Support for ISO 18000-6B protocol tags
- **Custom Frequency**: Support for custom frequency region settings

## Installation

```bash
cordova plugin add path/to/RfidPlugin_2.5
```

## Quick Start

### 1. Import Plugin

```javascript
var rfidPlugin = cordova.plugins.RfidPlugin;
```

### 2. Initialize RFID

```javascript
rfidPlugin.init(
    JSON.stringify({}),
    function(result) {
        if (result === 0) {
            console.log('RFID initialized successfully');
        } else {
            console.log('RFID initialization failed');
        }
    },
    function(error) {
        console.error('Initialization error:', error);
    }
);
```

### 3. Start Inventory

```javascript
var params = JSON.stringify({
    session: 0  // Session parameter 0-3
});

rfidPlugin.startInventory(
    params,
    function(result) {
        var data = JSON.parse(result);
        
        if (data.type === 'startInventory') {
            console.log('Inventory start result:', data.data);
        } else if (data.type === 'onInventoryTag') {
            var tagData = JSON.parse(data.data);
            console.log('EPC:', tagData.EPC);
            console.log('TID:', tagData.TID);
            console.log('RSSI:', tagData.RSSI);
        } else if (data.type === 'onInventoryTagEnd') {
            console.log('Inventory ended');
        }
    },
    function(error) {
        console.error('Inventory error:', error);
    }
);
```

### 4. Stop Inventory

```javascript
rfidPlugin.stopInventory(
    JSON.stringify({}),
    function(result) {
        console.log('Stop inventory:', result);
    },
    function(error) {
        console.error('Stop inventory error:', error);
    }
);
```

### 5. Release Resources

```javascript
rfidPlugin.release(
    JSON.stringify({}),
    function(result) {
        console.log('Resources released');
    },
    function(error) {
        console.error('Release error:', error);
    }
);
```

## API Documentation

### Important Notes

**All methods require parameters to be passed as a single JSON string:**

```javascript
// Correct usage
var args = JSON.stringify({
    epc: "E280689400005020DABBC14C",
    memBank: 1,
    wordAdd: 2,
    wordCnt: 6,
    pwArr: "00000000"
});
rfidPlugin.readTag(args, successCallback, errorCallback);

// Incorrect - will fail
rfidPlugin.readTag(epc, memBank, wordAdd, wordCnt, pwArr, successCallback, errorCallback);
```

**Callback Mechanism:**
- `startInventory()` and `inventorySingle()` use `KeepCallback` mechanism
- Success callback will be triggered multiple times
- Response format: `{type: "eventType", data: "eventData"}`

### Initialization and Release

#### init(args, successCallback, errorCallback)
Initialize RFID module

```javascript
rfidPlugin.init(
    JSON.stringify({}),
    function(result) {
        console.log('Init result:', result); // 0 = success
    },
    function(error) {
        console.error('Init error:', error);
    }
);
```

**Parameters:**
- `args`: Empty JSON string `"{}"`

**Returns:**
- `0`: Success
- Non-zero: Failure

#### release(args, successCallback, errorCallback)
Release RFID resources

```javascript
rfidPlugin.release(
    JSON.stringify({}),
    function(result) {
        console.log('Released');
    },
    function(error) {
        console.error('Release error:', error);
    }
);
```

**Note:** Must be called when exiting application

#### disConnect(args, successCallback, errorCallback)
Disconnect RFID

```javascript
rfidPlugin.disConnect(
    JSON.stringify({}),
    function(result) {
        console.log('Disconnected');
    },
    function(error) {
        console.error('Disconnect error:', error);
    }
);
```

### Tag Inventory

#### startInventory(args, successCallback, errorCallback)
Start batch inventory (uses KeepCallback)

```javascript
var args = JSON.stringify({
    session: 0  // Session 0-3
});

rfidPlugin.startInventory(
    args,
    function(result) {
        var resData = JSON.parse(result);
        
        switch(resData.type) {
            case 'startInventory':
                var startResult = parseInt(resData.data);
                console.log('Start result:', startResult);
                break;
                
            case 'onInventoryTag':
                var tagInfo = JSON.parse(resData.data);
                console.log('Tag found:', tagInfo);
                // tagInfo.EPC - Tag EPC
                // tagInfo.TID - Tag TID
                // tagInfo.RSSI - Signal strength
                break;
                
            case 'onInventoryTagEnd':
                console.log('Inventory complete');
                break;
        }
    },
    function(error) {
        console.error('Inventory error:', error);
    }
);
```

**Parameters:**
- `session`: Session value (0-3)

**Response Types:**
1. `startInventory`: Inventory start result
   - `data`: "0" (success) or error code
2. `onInventoryTag`: Tag discovered event
   - `data`: JSON string `{"EPC":"...", "TID":"...", "RSSI":"..."}`
3. `onInventoryTagEnd`: Inventory complete event

#### stopInventory(args, successCallback, errorCallback)
Stop inventory

```javascript
rfidPlugin.stopInventory(
    JSON.stringify({}),
    function(result) {
        console.log('Stop result:', result); // 0 = success
    },
    function(error) {
        console.error('Stop error:', error);
    }
);
```

**Returns:**
- `0`: Success
- Non-zero: Failure

#### inventorySingle(args, successCallback, errorCallback)
Single tag inventory (uses KeepCallback)

```javascript
rfidPlugin.inventorySingle(
    JSON.stringify({}),
    function(result) {
        var resData = JSON.parse(result);
        
        if (resData.type === 'inventorySingle') {
            console.log('Single inventory result:', resData.data);
        } else if (resData.type === 'onInventoryTag') {
            var tagInfo = JSON.parse(resData.data);
            console.log('Tag found:', tagInfo);
        }
    },
    function(error) {
        console.error('Single inventory error:', error);
    }
);
```

**Response:** Same as `startInventory()`

### Tag Read/Write

#### readTag(args, successCallback, errorCallback)
Read tag data by EPC

```javascript
var args = JSON.stringify({
    epc: "E280689400005020DABBC14C",
    memBank: 1,      // Memory bank
    wordAdd: 2,      // Start word address
    wordCnt: 6,      // Word count
    pwArr: "00000000" // Access password (HEX)
});

rfidPlugin.readTag(
    args,
    function(result) {
        console.log('Read data:', result); // HEX string
    },
    function(error) {
        console.error('Read error:', error);
    }
);
```

**Parameters:**
- `epc`: Tag EPC (HEX string)
- `memBank`: Memory bank
  - `0`: Reserved
  - `1`: EPC
  - `2`: TID
  - `3`: USER
- `wordAdd`: Start word address
- `wordCnt`: Number of words to read
- `pwArr`: Access password (8-digit HEX string)

**Returns:** Read data (HEX string)

#### readDataByTid(args, successCallback, errorCallback)
Read tag data by TID

```javascript
var args = JSON.stringify({
    tidStr: "E2806894000050200000001F",
    mem: 1,          // Memory bank
    wordPtr: 2,      // Start word address
    num: 6,          // Word count
    password: "00000000"
});

rfidPlugin.readDataByTid(
    args,
    function(result) {
        console.log('Read data:', result);
    },
    function(error) {
        console.error('Read error:', error);
    }
);
```

**Parameters:** Similar to `readTag()`, but uses `tidStr` instead of `epc`

#### writeTag(args, successCallback, errorCallback)
Write tag data by EPC

```javascript
var args = JSON.stringify({
    epc: "E280689400005020DABBC14C",
    btAryPassWord: "00000000",
    btMemBank: 1,
    btWordAdd: 2,
    btWordCnt: 6,
    btAryData: "313233343536373839414243"
});

rfidPlugin.writeTag(
    args,
    function(result) {
        if (result === 0) {
            console.log('Write successful');
        }
    },
    function(error) {
        console.error('Write error:', error);
    }
);
```

**Parameters:**
- `btAryData`: Write data (HEX string, length = btWordCnt * 4 hex chars)

**Returns:**
- `0`: Success
- Non-zero: Failure

#### writeTagByTid(args, successCallback, errorCallback)
Write tag data by TID

```javascript
var args = JSON.stringify({
    tidStr: "E2806894000050200000001F",
    mem: 1,
    wordPtr: 2,
    password: "00000000",
    data: "313233343536373839414243"
});

rfidPlugin.writeTagByTid(
    args,
    function(result) {
        console.log('Write result:', result);
    },
    function(error) {
        console.error('Write error:', error);
    }
);
```

#### WriteEPC(args, successCallback, errorCallback)
Write EPC directly

```javascript
var args = JSON.stringify({
    epcLen: 12,
    epc: "E280689400005020DABBC14C",
    password: "00000000"
});

rfidPlugin.WriteEPC(
    args,
    function(result) {
        console.log('Write EPC result:', result);
    },
    function(error) {
        console.error('Write EPC error:', error);
    }
);
```

**Parameters:**
- `epcLen`: EPC length in words (commonly 6 or 12)

### Tag Management

#### killTag(args, successCallback, errorCallback)
Kill tag by EPC

```javascript
var args = JSON.stringify({
    epc: "E280689400005020DABBC14C",
    btAryPassWord: "12345678"  // Kill password
});

rfidPlugin.killTag(
    args,
    function(result) {
        console.log('Kill result:', result);
    },
    function(error) {
        console.error('Kill error:', error);
    }
);
```

**WARNING:** This operation is irreversible! Tag cannot be recovered after being killed.

#### killbyTID(args, successCallback, errorCallback)
Kill tag by TID

```javascript
var args = JSON.stringify({
    tidlen: 12,
    tid: "E2806894000050200000001F",
    btAryPassWord: "12345678"
});

rfidPlugin.killbyTID(
    args,
    function(result) {
        console.log('Kill result:', result);
    },
    function(error) {
        console.error('Kill error:', error);
    }
);
```

#### lockTag(args, successCallback, errorCallback)
Lock tag by EPC

```javascript
var args = JSON.stringify({
    epc: "E280689400005020DABBC14C",
    btAryPassWord: "00000000",
    btMemBank: 1,
    btLockType: 1
});

rfidPlugin.lockTag(
    args,
    function(result) {
        console.log('Lock result:', result);
    },
    function(error) {
        console.error('Lock error:', error);
    }
);
```

**Parameters:**
- `btMemBank`: Memory bank to lock (0-3)
- `btLockType`: Lock type
  - `0`: Unlock
  - `1`: Lock (can unlock with password)
  - `2`: Permanent lock (cannot unlock)
  - `3`: Permanent unlock

#### lockbyTID(args, successCallback, errorCallback)
Lock tag by TID

```javascript
var args = JSON.stringify({
    tidlen: 12,
    tid: "E2806894000050200000001F",
    btMemBank: 1,
    btLockType: 1,
    btAryPassWord: "00000000"
});

rfidPlugin.lockbyTID(
    args,
    function(result) {
        console.log('Lock result:', result);
    },
    function(error) {
        console.error('Lock error:', error);
    }
);
```

### Power and Frequency

#### setOutputPower(args, successCallback, errorCallback)
Set output power

```javascript
var args = JSON.stringify({
    power: 26  // Power in dBm
});

rfidPlugin.setOutputPower(
    args,
    function(result) {
        console.log('Set power result:', result);
    },
    function(error) {
        console.error('Set power error:', error);
    }
);
```

**Parameters:**
- `power`: Power value, typically 5-33 dBm (device-dependent)

#### getOutputPower(args, successCallback, errorCallback)
Get current output power

```javascript
rfidPlugin.getOutputPower(
    JSON.stringify({}),
    function(result) {
        console.log('Current power:', result, 'dBm');
    },
    function(error) {
        console.error('Get power error:', error);
    }
);
```

#### setFrequencyRegion(args, successCallback, errorCallback)
Set frequency region

```javascript
var args = JSON.stringify({
    btRegion: 1,        // Region code
    btStartRegion: 0,   // Start frequency point
    btEndRegion: 49     // End frequency point
});

rfidPlugin.setFrequencyRegion(
    args,
    function(result) {
        console.log('Set frequency result:', result);
    },
    function(error) {
        console.error('Set frequency error:', error);
    }
);
```

**Region Codes:**
- `1`: China2 (920-925MHz)
- `2`: USA (902-928MHz)
- `4`: Europe (865-868MHz)
- `8`: China1 (840-845MHz)

#### getFrequencyRegion(args, successCallback, errorCallback)
Get current frequency region

```javascript
rfidPlugin.getFrequencyRegion(
    JSON.stringify({}),
    function(result) {
        console.log('Frequency region:', result);
    },
    function(error) {
        console.error('Get frequency error:', error);
    }
);
```

### Mask Filtering

#### addMask(args, successCallback, errorCallback)
Add tag filter mask

```javascript
var args = JSON.stringify({
    mem: 1,              // Memory bank (1=EPC)
    startAddress: 32,    // Start bit address
    len: 96,             // Mask length in bits
    data: "E2806894"     // Mask data (HEX)
});

rfidPlugin.addMask(
    args,
    function(result) {
        console.log('Mask added');
    },
    function(error) {
        console.error('Add mask error:', error);
    }
);
```

**Description:** Only tags matching the mask will be inventoried

#### clearMask(args, successCallback, errorCallback)
Clear all masks

```javascript
rfidPlugin.clearMask(
    JSON.stringify({}),
    function(result) {
        console.log('Masks cleared');
    },
    function(error) {
        console.error('Clear mask error:', error);
    }
);
```

### Query Mode

#### setQueryMode(args, successCallback, errorCallback)
Set query mode

```javascript
var args = JSON.stringify({
    mode: 0  // Query mode
});

rfidPlugin.setQueryMode(
    args,
    function(result) {
        console.log('Query mode set');
    },
    function(error) {
        console.error('Set mode error:', error);
    }
);
```

**Modes:**
- `0`: EPC only
- `1`: EPC + TID
- `2`: EPC + USER

#### getQueryMode(args, successCallback, errorCallback)
Get current query mode

```javascript
rfidPlugin.getQueryMode(
    JSON.stringify({}),
    function(result) {
        console.log('Query mode:', result);
    },
    function(error) {
        console.error('Get mode error:', error);
    }
);
```

### Device Information

#### getFirmwareVersion(args, successCallback, errorCallback)
Get firmware version

```javascript
rfidPlugin.getFirmwareVersion(
    JSON.stringify({}),
    function(result) {
        console.log('Firmware version:', result);
    },
    function(error) {
        console.error('Get version error:', error);
    }
);
```

#### getModuleFirmware(args, successCallback, errorCallback)
Get module firmware

```javascript
rfidPlugin.getModuleFirmware(
    JSON.stringify({}),
    function(result) {
        console.log('Module firmware:', result);
    },
    function(error) {
        console.error('Get firmware error:', error);
    }
);
```

### ISO 18000-6B Operations

#### iso180006BInventory(args, successCallback, errorCallback)
Inventory 6B tags

```javascript
rfidPlugin.iso180006BInventory(
    JSON.stringify({}),
    function(result) {
        console.log('6B inventory result:', result);
    },
    function(error) {
        console.error('6B inventory error:', error);
    }
);
```

#### iso180006BReadTag(args, successCallback, errorCallback)
Read 6B tag

```javascript
var args = JSON.stringify({
    btAryUID: "E2806894000050200000001F",
    btWordAdd: 0,
    btWordCnt: 4
});

rfidPlugin.iso180006BReadTag(
    args,
    function(result) {
        console.log('6B read result:', result);
    },
    function(error) {
        console.error('6B read error:', error);
    }
);
```

#### iso180006BWriteTag(args, successCallback, errorCallback)
Write 6B tag

```javascript
var args = JSON.stringify({
    btAryUID: "E2806894000050200000001F",
    btWordAdd: 0,
    btWordCnt: 4,
    btAryBuffer: "31323334353637383941424344"
});

rfidPlugin.iso180006BWriteTag(
    args,
    function(result) {
        console.log('6B write result:', result);
    },
    function(error) {
        console.error('6B write error:', error);
    }
);
```

#### iso180006BLockTag(args, successCallback, errorCallback)
Lock 6B tag

```javascript
var args = JSON.stringify({
    btAryUID: "E2806894000050200000001F",
    btWordAdd: 0
});

rfidPlugin.iso180006BLockTag(
    args,
    function(result) {
        console.log('6B lock result:', result);
    },
    function(error) {
        console.error('6B lock error:', error);
    }
);
```

#### iso180006BQueryLockTag(args, successCallback, errorCallback)
Query 6B tag lock status

```javascript
var args = JSON.stringify({
    btAryUID: "E2806894000050200000001F",
    btWordAdd: 0
});

rfidPlugin.iso180006BQueryLockTag(
    args,
    function(result) {
        console.log('6B lock status:', result);
    },
    function(error) {
        console.error('6B query lock error:', error);
    }
);
```

## Complete Example

```javascript
// Initialize on device ready
document.addEventListener('deviceready', function() {
    var rfidPlugin = cordova.plugins.RfidPlugin;
    
    // Initialize RFID
    rfidPlugin.init(
        JSON.stringify({}),
        function(result) {
            if (result === 0) {
                console.log('RFID initialized');
                startScanning();
            }
        },
        function(error) {
            console.error('Init error:', error);
        }
    );
    
    function startScanning() {
        // Set power
        rfidPlugin.setOutputPower(
            JSON.stringify({ power: 26 }),
            function() {
                console.log('Power set to 26 dBm');
            },
            function(err) {
                console.error('Set power error:', err);
            }
        );
        
        // Set query mode to EPC+TID
        rfidPlugin.setQueryMode(
            JSON.stringify({ mode: 1 }),
            function() {
                console.log('Query mode set to EPC+TID');
            },
            function(err) {
                console.error('Set mode error:', err);
            }
        );
        
        // Start inventory
        rfidPlugin.startInventory(
            JSON.stringify({ session: 0 }),
            function(result) {
                var resData = JSON.parse(result);
                
                if (resData.type === 'onInventoryTag') {
                    var tagInfo = JSON.parse(resData.data);
                    console.log('Tag found:');
                    console.log('  EPC:', tagInfo.EPC);
                    console.log('  TID:', tagInfo.TID);
                    console.log('  RSSI:', tagInfo.RSSI);
                    
                    // Read tag data
                    readTagData(tagInfo.EPC);
                } else if (resData.type === 'onInventoryTagEnd') {
                    console.log('Inventory complete');
                }
            },
            function(error) {
                console.error('Inventory error:', error);
            }
        );
    }
    
    function readTagData(epc) {
        var readArgs = JSON.stringify({
            epc: epc,
            memBank: 3,      // USER area
            wordAdd: 0,
            wordCnt: 4,
            pwArr: "00000000"
        });
        
        rfidPlugin.readTag(
            readArgs,
            function(data) {
                console.log('Read data from', epc, ':', data);
            },
            function(error) {
                console.error('Read error:', error);
            }
        );
    }
    
    function stopScanning() {
        rfidPlugin.stopInventory(
            JSON.stringify({}),
            function() {
                console.log('Inventory stopped');
            },
            function(error) {
                console.error('Stop error:', error);
            }
        );
    }
    
    // Cleanup on pause
    document.addEventListener('pause', function() {
        stopScanning();
        rfidPlugin.release(
            JSON.stringify({}),
            function() {
                console.log('Resources released');
            },
            function(error) {
                console.error('Release error:', error);
            }
        );
    });
});
```

## Important Notes

1. **Parameter Format**:
   - ALL parameters must be wrapped in a single JSON string
   - Use `JSON.stringify()` to convert object to string
   - Incorrect parameter format will cause method call failure

2. **KeepCallback Mechanism**:
   - `startInventory()` and `inventorySingle()` use persistent callbacks
   - Success callback will be triggered multiple times
   - Parse `result` to get `{type, data}` structure

3. **Memory Banks**:
   - `0`: Reserved (passwords)
   - `1`: EPC (tag identifier)
   - `2`: TID (unique chip ID, read-only)
   - `3`: USER (custom data)

4. **Data Format**:
   - All tag data uses HEX string format
   - Passwords are 8-digit HEX strings (4 bytes)
   - 1 Word = 2 Bytes = 4 HEX characters

5. **Lock Types**:
   - Type 0: Unlock
   - Type 1: Lock (unlockable with password)
   - Type 2: Permanent lock (cannot unlock)
   - Type 3: Permanent unlock

6. **Session Parameter**:
   - Range: 0-3
   - Used for tag inventory anti-collision
   - Session 0: Tags re-enter inventory quickly
   - Sessions 1-3: Tags maintain state longer

7. **Power Settings**:
   - Higher power = longer range but more heat
   - Lower power = shorter range
   - Test optimal value for your environment

8. **Resource Management**:
   - Call `init()` before use
   - Call `release()` when done
   - Handle app pause/resume events

## Troubleshooting

### Initialization Fails
- Confirm device supports RFID
- Check if RFID module is occupied by another app
- Review logcat for detailed errors

### No Tags Found
- Check output power (`getOutputPower()`)
- Verify frequency region is correct
- Check if mask filtering is active
- Confirm tags are within range

### Read/Write Fails
- Verify access password is correct
- Check memory bank and address are valid
- Confirm tag is not locked
- Ensure data length matches word count

### KeepCallback Not Triggering
- Verify using `startInventory()` or `inventorySingle()`
- Check callback function is correctly defined
- Parse result to extract `type` and `data`

## Requirements

- **Cordova**: 6.0+
- **Android**: 4.4+ (API 19+)
- **Dependencies**: 
  - URFIDLibrary-v2.5.0218.aar
  - platform_sdk_v4.1.0326.jar
  - Gson

## Technical Support

For technical support, please contact UROVO technical support team.

## License

Copyright © UROVO Technology Co., Ltd.
