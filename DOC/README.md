# UROVO RFID Cordova Plugin 2.5

Cordova plugin for UROVO UHF RFID SDK 2.5, 提供超高频RFID标签读写功能支持。

## 平台支持

- Android

## 功能特性

- **标签盘点**: EPC-C1G2(ISO 18000-6C)协议标签盘点
- **标签读写**: EPC/TID/USER/Reserved区域数据读取与写入
- **单标签操作**: 单标签盘点、读取、写入
- **TID操作**: 基于TID的读写、Kill和Lock操作
- **标签管理**: Kill、Lock等高级操作
- **参数配置**: 功率、频率、会话、查询模式等
- **过滤设置**: 支持标签数据掩码过滤
- **ISO 18000-6B**: 支持ISO 18000-6B协议标签操作
- **自定义频率**: 支持自定义频率区域设置

## 安装

```bash
cordova plugin add path/to/RfidPlugin_2.5
```

## 快速开始

### 1. 引入插件

```javascript
var rfidPlugin = cordova.plugins.RfidPlugin;
```

### 2. 初始化RFID

```javascript
rfidPlugin.init(
    JSON.stringify({}),
    function(result) {
        if (result === 0) {
            console.log('RFID初始化成功');
        } else {
            console.log('RFID初始化失败');
        }
    },
    function(error) {
        console.error('初始化错误:', error);
    }
);
```

### 3. 开始盘点

```javascript
var params = JSON.stringify({
    session: 0  // 会话参数 0-3
});

rfidPlugin.startInventory(
    params,
    function(result) {
        var data = JSON.parse(result);
        
        if (data.type === 'startInventory') {
            console.log('盘点启动结果:', data.data);
        } else if (data.type === 'onInventoryTag') {
            var tagData = JSON.parse(data.data);
            console.log('EPC:', tagData.EPC);
            console.log('TID:', tagData.TID);
            console.log('RSSI:', tagData.RSSI);
        } else if (data.type === 'onInventoryTagEnd') {
            console.log('盘点结束');
        }
    },
    function(error) {
        console.error('盘点错误:', error);
    }
);
```

### 4. 停止盘点

```javascript
rfidPlugin.stopInventory(
    JSON.stringify({}),
    function(result) {
        console.log('停止盘点:', result);
    },
    function(error) {
        console.error('停止盘点错误:', error);
    }
);
```

### 5. 释放资源

```javascript
rfidPlugin.release(
    JSON.stringify({}),
    function(result) {
        console.log('资源已释放');
    },
    function(error) {
        console.error('释放错误:', error);
    }
);
```

## API文档

### 初始化与释放

#### init(params, success, error)
初始化RFID SDK

```javascript
rfidPlugin.init(
    JSON.stringify({}),
    function(result) {
        // result: 0=成功, -1=失败
    },
    function(error) {}
);
```

**返回值:**
- `0`: 初始化成功
- `-1`: 初始化失败

#### release(params, success, error)
释放RFID资源

```javascript
rfidPlugin.release(
    JSON.stringify({}),
    function(result) {},
    function(error) {}
);
```

#### disConnect(params, success, error)
断开RFID连接

```javascript
rfidPlugin.disConnect(
    JSON.stringify({}),
    function(result) {},
    function(error) {}
);
```

#### isConnected(params, success, error)
检查RFID是否已连接

```javascript
rfidPlugin.isConnected(
    JSON.stringify({}),
    function(result) {
        // result: "true" 或 "false"
        var connected = result === "true";
    },
    function(error) {}
);
```

### 标签盘点

#### startInventory(params, success, error)
开始标签盘点

```javascript
var params = JSON.stringify({
    session: 0  // 会话参数: 0-3
});

rfidPlugin.startInventory(
    params,
    function(result) {
        var data = JSON.parse(result);
        // data.type: 'startInventory' | 'onInventoryTag' | 'onInventoryTagEnd'
        // data.data: 相应的数据
    },
    function(error) {}
);
```

**参数:**
- `session`: 会话参数 (0-3)

**回调数据类型:**

1. **startInventory** - 盘点启动结果
```json
{
    "type": "startInventory",
    "data": 0
}
```

2. **onInventoryTag** - 盘点到标签
```json
{
    "type": "onInventoryTag",
    "data": "{\"EPC\":\"E280689400005120C89696CA\",\"TID\":\"E2801190200052126C46A0A4\",\"RSSI\":\"-45\"}"
}
```

3. **onInventoryTagEnd** - 盘点结束
```json
{
    "type": "onInventoryTagEnd",
    "data": ""
}
```

#### stopInventory(params, success, error)
停止标签盘点

```javascript
rfidPlugin.stopInventory(
    JSON.stringify({}),
    function(result) {
        // result: 0=成功
    },
    function(error) {}
);
```

#### inventorySingle(params, success, error)
单标签盘点

```javascript
rfidPlugin.inventorySingle(
    JSON.stringify({}),
    function(result) {
        var data = JSON.parse(result);
        // data.type: 'inventorySingle'
        // data.data: 返回码
    },
    function(error) {}
);
```

### 标签读取

#### readTag(params, success, error)
读取标签数据

```javascript
var params = JSON.stringify({
    epc: "E280689400005120C89696CA",     // 标签EPC
    btAryPassWord: "00000000",            // 访问密码(HEX,8位)
    btMemBank: 3,                         // 存储区域: 0=Reserved, 1=EPC, 2=TID, 3=USER
    btWordAdd: 0,                         // 起始地址(字)
    btWordCnt: 6                          // 读取字数
});

rfidPlugin.readTag(
    params,
    function(result) {
        // result: 读取的数据(HEX字符串)
        console.log('读取数据:', result);
    },
    function(error) {}
);
```

**参数:**
- `epc`: 标签EPC (HEX字符串)
- `btAryPassWord`: 访问密码 (HEX字符串,8位)
- `btMemBank`: 存储区域
  - `0`: Reserved
  - `1`: EPC
  - `2`: TID
  - `3`: USER
- `btWordAdd`: 起始地址(以字为单位)
- `btWordCnt`: 读取字数

**返回值:** 读取的数据(HEX字符串)

#### readDataByTid(params, success, error)
通过TID读取标签数据

```javascript
var params = JSON.stringify({
    tidStr: "E2801190200052126C46A0A4",   // 标签TID
    mem: 3,                                // 存储区域
    wordPtr: 0,                            // 起始地址
    num: 6,                                // 读取字数
    password: "00000000"                   // 访问密码
});

rfidPlugin.readDataByTid(
    params,
    function(result) {
        console.log('读取数据:', result);
    },
    function(error) {}
);
```

### 标签写入

#### writeTag(params, success, error)
写入标签数据

```javascript
var params = JSON.stringify({
    epc: "E280689400005120C89696CA",      // 标签EPC
    btAryPassWord: "00000000",             // 访问密码
    btMemBank: 3,                          // 存储区域
    btWordAdd: 0,                          // 起始地址
    btWordCnt: 6,                          // 写入字数
    btAryData: "313233343536373839303132" // 写入数据(HEX)
});

rfidPlugin.writeTag(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
        console.log('写入结果:', result);
    },
    function(error) {}
);
```

**参数:**
- `epc`: 标签EPC
- `btAryPassWord`: 访问密码
- `btMemBank`: 存储区域 (0-3)
- `btWordAdd`: 起始地址
- `btWordCnt`: 写入字数
- `btAryData`: 写入数据 (HEX字符串)

**返回值:**
- `0`: 成功
- `非0`: 失败

#### writeTagByTid(params, success, error)
通过TID写入标签数据

```javascript
var params = JSON.stringify({
    tidStr: "E2801190200052126C46A0A4",   // 标签TID
    mem: 3,                                // 存储区域
    wordPtr: 0,                            // 起始地址
    password: "00000000",                  // 访问密码
    data: "313233343536"                   // 写入数据(HEX)
});

rfidPlugin.writeTagByTid(
    params,
    function(result) {
        console.log('写入结果:', result);
    },
    function(error) {}
);
```

#### WriteEPC(params, success, error)
写入EPC

```javascript
var params = JSON.stringify({
    epcLen: 12,                           // EPC长度(字节数)
    epc: "E280689400005120C89696CA",      // 新EPC
    password: "00000000"                  // 访问密码
});

rfidPlugin.WriteEPC(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
    },
    function(error) {}
);
```

### 标签Kill

#### killTag(params, success, error)
Kill标签

```javascript
var params = JSON.stringify({
    epc: "E280689400005120C89696CA",     // 标签EPC
    btAryPassWord: "12345678"             // Kill密码(HEX,8位)
});

rfidPlugin.killTag(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
    },
    function(error) {}
);
```

**警告:** Kill操作不可逆，标签将永久失效。

#### killbyTID(params, success, error)
通过TID Kill标签

```javascript
var params = JSON.stringify({
    tidlen: 12,                          // TID长度(字节数)
    tid: "E2801190200052126C46A0A4",     // 标签TID
    btAryPassWord: "12345678"            // Kill密码
});

rfidPlugin.killbyTID(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
    },
    function(error) {}
);
```

### 标签Lock

#### lockTag(params, success, error)
Lock标签

```javascript
var params = JSON.stringify({
    epc: "E280689400005120C89696CA",     // 标签EPC
    btAryPassWord: "00000000",            // 访问密码
    btMemBank: 3,                         // 存储区域
    btLockType: 1                         // 锁定类型
});

rfidPlugin.lockTag(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
    },
    function(error) {}
);
```

**参数:**
- `btMemBank`: 存储区域 (0-3)
- `btLockType`: 锁定类型
  - `0`: 解锁
  - `1`: 锁定
  - `2`: 永久锁定
  - `3`: 永久解锁

#### lockbyTID(params, success, error)
通过TID Lock标签

```javascript
var params = JSON.stringify({
    tidlen: 12,                          // TID长度
    tid: "E2801190200052126C46A0A4",     // 标签TID
    btMemBank: 3,                        // 存储区域
    btLockType: 1,                       // 锁定类型
    btAryPassWord: "00000000"            // 访问密码
});

rfidPlugin.lockbyTID(
    params,
    function(result) {},
    function(error) {}
);
```

### 参数配置

#### setOutputPower(params, success, error)
设置输出功率

```javascript
var params = JSON.stringify({
    power: 26  // 功率值: 5-30 dBm
});

rfidPlugin.setOutputPower(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
    },
    function(error) {}
);
```

#### getOutputPower(params, success, error)
获取当前输出功率

```javascript
rfidPlugin.getOutputPower(
    JSON.stringify({}),
    function(result) {
        // result: 功率值(数字)
        console.log('当前功率:', result, 'dBm');
    },
    function(error) {}
);
```

#### setFrequencyRegion(params, success, error)
设置频率区域

```javascript
var params = JSON.stringify({
    btRegion: 1,        // 区域: 1=中国, 2=美国, 3=欧洲, 等
    btStartRegion: 0,   // 起始频点
    btEndRegion: 0      // 结束频点
});

rfidPlugin.setFrequencyRegion(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
    },
    function(error) {}
);
```

**参数:**
- `btRegion`: 频率区域
  - `1`: 中国 (920~925MHz)
  - `2`: 美国 (902~928MHz)
  - `3`: 欧洲 (865~868MHz)
  - `4`: 韩国
  - `6`: 日本
  - `8`: 自定义
- `btStartRegion`: 起始频点
- `btEndRegion`: 结束频点

#### getFrequencyRegion(params, success, error)
获取当前频率区域

```javascript
rfidPlugin.getFrequencyRegion(
    JSON.stringify({}),
    function(result) {
        console.log('频率区域:', result);
    },
    function(error) {}
);
```

#### setCustomRegion(params, success, error)
设置自定义频率区域

```javascript
var params = JSON.stringify({
    flags: 1,         // Flags
    freSpace: 250,    // 频率间隔(KHz)
    freNum: 20,       // 频点数量
    startFre: 920625  // 起始频率(KHz)
});

rfidPlugin.setCustomRegion(
    params,
    function(result) {},
    function(error) {}
);
```

#### getCustomRegion(params, success, error)
获取自定义频率区域配置

```javascript
rfidPlugin.getCustomRegion(
    JSON.stringify({}),
    function(result) {
        var region = JSON.parse(result);
        console.log('自定义频率配置:', region);
    },
    function(error) {}
);
```

### 查询模式与会话

#### setQueryMode(params, success, error)
设置查询模式

```javascript
var params = JSON.stringify({
    mode: 0  // 查询模式: 0-4
});

rfidPlugin.setQueryMode(
    params,
    function(result) {},
    function(error) {}
);
```

#### getQueryMode(params, success, error)
获取当前查询模式

```javascript
rfidPlugin.getQueryMode(
    JSON.stringify({}),
    function(result) {
        // result: 查询模式(数字)
    },
    function(error) {}
);
```

#### setInventoryParameter(params, success, error)
设置盘点参数

```javascript
var params = JSON.stringify({
    params: JSON.stringify({
        session: 0,
        target: 0
    })
});

rfidPlugin.setInventoryParameter(
    params,
    function(result) {},
    function(error) {}
);
```

### 标签过滤

#### addMask(params, success, error)
添加标签掩码过滤

```javascript
var params = JSON.stringify({
    mem: 1,              // 存储区域: 1=EPC
    startAddress: 32,    // 起始位地址
    len: 96,             // 长度(位)
    data: "E280689400"   // 匹配数据(HEX)
});

rfidPlugin.addMask(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
    },
    function(error) {}
);
```

#### clearMask(params, success, error)
清除所有掩码过滤

```javascript
rfidPlugin.clearMask(
    JSON.stringify({}),
    function(result) {},
    function(error) {}
);
```

### 设备信息

#### getFirmwareVersion(params, success, error)
获取固件版本

```javascript
rfidPlugin.getFirmwareVersion(
    JSON.stringify({}),
    function(result) {
        console.log('固件版本:', result);
    },
    function(error) {}
);
```

#### getModuleFirmware(params, success, error)
获取模块固件版本

```javascript
rfidPlugin.getModuleFirmware(
    JSON.stringify({}),
    function(result) {
        console.log('模块固件版本:', result);
    },
    function(error) {}
);
```

#### getDeviceId(params, success, error)
获取设备ID

```javascript
rfidPlugin.getDeviceId(
    JSON.stringify({}),
    function(result) {
        console.log('设备ID:', result);
    },
    function(error) {}
);
```

#### getReaderType(params, success, error)
获取读写器类型

```javascript
rfidPlugin.getReaderType(
    JSON.stringify({}),
    function(result) {
        console.log('读写器类型:', result);
    },
    function(error) {}
);
```

#### getReaderTemperature(params, success, error)
获取读写器温度

```javascript
rfidPlugin.getReaderTemperature(
    JSON.stringify({}),
    function(result) {
        console.log('读写器温度:', result);
    },
    function(error) {}
);
```

### 高级功能

#### setScanInterval(params, success, error)
设置扫描间隔

```javascript
var params = JSON.stringify({
    interval: 100  // 间隔时间(毫秒)
});

rfidPlugin.setScanInterval(
    params,
    function(result) {},
    function(error) {}
);
```

#### getScanInterval(params, success, error)
获取扫描间隔

```javascript
rfidPlugin.getScanInterval(
    JSON.stringify({}),
    function(result) {
        console.log('扫描间隔:', result, 'ms');
    },
    function(error) {}
);
```

#### setProfile(params, success, error)
设置Profile

```javascript
var params = JSON.stringify({
    param: 1  // Profile参数
});

rfidPlugin.setProfile(
    params,
    function(result) {},
    function(error) {}
);
```

#### setRange(params, success, error)
设置读取距离

```javascript
var params = JSON.stringify({
    range: 1  // 距离档位
});

rfidPlugin.setRange(
    params,
    function(result) {},
    function(error) {}
);
```

#### getRange(params, success, error)
获取读取距离设置

```javascript
rfidPlugin.getRange(
    JSON.stringify({}),
    function(result) {
        console.log('读取距离档位:', result);
    },
    function(error) {}
);
```

#### startRead(params, success, error)
启动连续读取

```javascript
rfidPlugin.startRead(
    JSON.stringify({}),
    function(result) {},
    function(error) {}
);
```

#### scanRfid(params, success, error)
单次扫描RFID

```javascript
rfidPlugin.scanRfid(
    JSON.stringify({}),
    function(result) {},
    function(error) {}
);
```

### ISO 18000-6B标签操作

#### iso180006BInventory(params, success, error)
盘点ISO 18000-6B标签

```javascript
rfidPlugin.iso180006BInventory(
    JSON.stringify({}),
    function(result) {
        var data = JSON.parse(result);
        console.log('6B标签列表:', data.data);
    },
    function(error) {}
);
```

#### iso180006BReadTag(params, success, error)
读取ISO 18000-6B标签

```javascript
var params = JSON.stringify({
    btAryUID: "0102030405060708",  // UID
    btWordAdd: 0,                   // 起始地址
    btWordCnt: 4                    // 读取字数
});

rfidPlugin.iso180006BReadTag(
    params,
    function(result) {
        console.log('读取数据:', result);
    },
    function(error) {}
);
```

#### iso180006BWriteTag(params, success, error)
写入ISO 18000-6B标签

```javascript
var params = JSON.stringify({
    btAryUID: "0102030405060708",  // UID
    btWordAdd: 0,                   // 起始地址
    btWordCnt: 4,                   // 写入字数
    btAryBuffer: "31323334"         // 数据(HEX)
});

rfidPlugin.iso180006BWriteTag(
    params,
    function(result) {
        // result: 0=成功, 非0=失败
    },
    function(error) {}
);
```

#### iso180006BLockTag(params, success, error)
Lock ISO 18000-6B标签

```javascript
var params = JSON.stringify({
    btAryUID: "0102030405060708",  // UID
    btWordAdd: 0                    // 地址
});

rfidPlugin.iso180006BLockTag(
    params,
    function(result) {},
    function(error) {}
);
```

#### iso180006BQueryLockTag(params, success, error)
查询ISO 18000-6B标签Lock状态

```javascript
var params = JSON.stringify({
    btAryUID: "0102030405060708",  // UID
    btWordAdd: 0,                   // 地址
    lockState: 0                    // Lock状态
});

rfidPlugin.iso180006BQueryLockTag(
    params,
    function(result) {},
    function(error) {}
);
```

## 完整示例

```javascript
var rfidPlugin = cordova.plugins.RfidPlugin;
var inventoryTags = [];

// 初始化RFID
function initRFID() {
    rfidPlugin.init(
        JSON.stringify({}),
        function(result) {
            if (result === 0) {
                console.log('RFID初始化成功');
                // 设置功率
                setOutputPower(26);
            } else {
                console.error('RFID初始化失败');
            }
        },
        function(error) {
            console.error('初始化错误:', error);
        }
    );
}

// 设置输出功率
function setOutputPower(power) {
    var params = JSON.stringify({
        power: power
    });
    
    rfidPlugin.setOutputPower(
        params,
        function(result) {
            if (result === 0) {
                console.log('功率设置成功:', power, 'dBm');
            }
        },
        function(error) {
            console.error('设置功率错误:', error);
        }
    );
}

// 开始盘点
function startInventory() {
    inventoryTags = [];
    
    var params = JSON.stringify({
        session: 0
    });
    
    rfidPlugin.startInventory(
        params,
        function(result) {
            var data = JSON.parse(result);
            
            if (data.type === 'startInventory') {
                console.log('盘点启动结果:', data.data);
            } else if (data.type === 'onInventoryTag') {
                var tagData = JSON.parse(data.data);
                
                // 避免重复标签
                if (!inventoryTags.some(tag => tag.EPC === tagData.EPC)) {
                    inventoryTags.push(tagData);
                    console.log('发现标签:', tagData.EPC, 'RSSI:', tagData.RSSI);
                }
            } else if (data.type === 'onInventoryTagEnd') {
                console.log('盘点结束,共发现', inventoryTags.length, '个标签');
            }
        },
        function(error) {
            console.error('盘点错误:', error);
        }
    );
}

// 停止盘点
function stopInventory() {
    rfidPlugin.stopInventory(
        JSON.stringify({}),
        function(result) {
            console.log('停止盘点成功,返回码:', result);
        },
        function(error) {
            console.error('停止盘点错误:', error);
        }
    );
}

// 读取标签
function readTag(epc) {
    var params = JSON.stringify({
        epc: epc,
        btAryPassWord: "00000000",
        btMemBank: 3,  // USER区
        btWordAdd: 0,
        btWordCnt: 6
    });
    
    rfidPlugin.readTag(
        params,
        function(result) {
            console.log('读取数据:', result);
        },
        function(error) {
            console.error('读取错误:', error);
        }
    );
}

// 写入标签
function writeTag(epc, data) {
    var params = JSON.stringify({
        epc: epc,
        btAryPassWord: "00000000",
        btMemBank: 3,
        btWordAdd: 0,
        btWordCnt: 6,
        btAryData: data  // HEX字符串
    });
    
    rfidPlugin.writeTag(
        params,
        function(result) {
            if (result === 0) {
                console.log('写入成功');
            } else {
                console.log('写入失败,错误码:', result);
            }
        },
        function(error) {
            console.error('写入错误:', error);
        }
    );
}

// 释放资源
function releaseRFID() {
    rfidPlugin.release(
        JSON.stringify({}),
        function(result) {
            console.log('RFID资源已释放');
        },
        function(error) {
            console.error('释放错误:', error);
        }
    );
}

// 页面加载时初始化
document.addEventListener('deviceready', function() {
    initRFID();
}, false);

// 页面关闭时释放资源
document.addEventListener('pause', function() {
    stopInventory();
    releaseRFID();
}, false);
```

## 注意事项

1. **参数格式**: 所有参数必须通过`JSON.stringify()`转换为JSON字符串
2. **回调保持**: startInventory和inventorySingle使用KeepCallback机制，会多次回调
3. **HEX格式**: 所有HEX数据使用字符串格式，不带`0x`前缀
4. **初始化**: 必须先调用`init()`并等待成功后才能进行其他操作
5. **资源释放**: 页面销毁时必须调用`release()`释放资源
6. **功率设置**: 输出功率5-30dBm，建议26dBm以下
7. **Kill操作**: Kill操作不可逆，谨慎使用
8. **Perma-lock**: 永久锁定后无法解锁，谨慎使用

## 版本要求

- **Cordova**: 6.0+
- **Android SDK**: API 21+
- **依赖库**:
  - URFIDLibrary-v2.4.0621.aar
  - platform_sdk_v4.1.0326.jar
  - gson

## 技术支持

如需技术支持，请联系UROVO技术支持团队。

## License

Copyright © UROVO Technology Co., Ltd.
