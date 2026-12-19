/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 100.0, "KoPercent": 0.0};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [1.0, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [1.0, 500, 1500, "TC-JM-CUS-002_轻度并发有效登录"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-CUS-006_不存在账号并发校验"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-CUS-003_常规并发有效登录"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-ADM-002_柜员有效登录基准"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-ADM-006_管理端错误密码并发校验"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-CUS-005_错误密码并发校验"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-ADM-004_柜员常规并发有效登录"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-CUS-001_单用户有效登录基准"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-CUS-004_峰值压力有效登录"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-ADM-001_管理员有效登录基准"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-ADM-003_管理员常规并发有效登录"], "isController": false}, {"data": [1.0, 500, 1500, "TC-JM-ADM-005_管理端峰值压力有效登录"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 18350, 0, 0.0, 18.52713896457759, 0, 68, 21.0, 30.0, 33.0, 41.0, 1694.211060843874, 455.2892882697812, 497.28598395231285], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["TC-JM-CUS-002_轻度并发有效登录", 500, 0, 0.0, 2.692000000000001, 1, 5, 3.0, 3.0, 4.0, 4.0, 1672.2408026755852, 276.8015781772575, 485.7826870819398], "isController": false}, {"data": ["TC-JM-CUS-006_不存在账号并发校验", 250, 0, 0.0, 2.9800000000000004, 2, 5, 3.0, 4.0, 4.0, 5.0, 1592.3566878980891, 2720.6595839968154, 486.632912022293], "isController": false}, {"data": ["TC-JM-CUS-003_常规并发有效登录", 2000, 0, 0.0, 10.091500000000003, 2, 16, 10.0, 12.0, 13.0, 15.0, 1924.9278152069298, 318.62818816169397, 559.187770692974], "isController": false}, {"data": ["TC-JM-ADM-002_柜员有效登录基准", 200, 0, 0.0, 1.2899999999999994, 0, 2, 1.0, 2.0, 2.0, 2.0, 719.4244604316547, 123.02228529676258, 212.6903945593525], "isController": false}, {"data": ["TC-JM-ADM-006_管理端错误密码并发校验", 500, 0, 0.0, 5.8540000000000045, 1, 11, 6.0, 7.0, 8.0, 10.0, 1666.6666666666667, 2557.91015625, 507.71484375], "isController": false}, {"data": ["TC-JM-CUS-005_错误密码并发校验", 500, 0, 0.0, 6.419999999999997, 2, 13, 6.0, 7.0, 8.0, 12.0, 1479.2899408284025, 2518.80894045858, 446.3006194526627], "isController": false}, {"data": ["TC-JM-ADM-004_柜员常规并发有效登录", 2000, 0, 0.0, 10.842499999999994, 2, 16, 11.0, 13.0, 14.0, 15.0, 1818.181818181818, 311.6122159090909, 537.0561079545454], "isController": false}, {"data": ["TC-JM-CUS-001_单用户有效登录基准", 200, 0, 0.0, 1.92, 1, 27, 2.0, 3.0, 3.0, 3.990000000000009, 405.67951318458415, 66.99456452839756, 117.954091658215], "isController": false}, {"data": ["TC-JM-CUS-004_峰值压力有效登录", 5000, 0, 0.0, 25.26480000000004, 2, 67, 24.0, 32.0, 34.0, 42.0, 1940.2405898331394, 321.16287107101283, 563.6361018141249], "isController": false}, {"data": ["TC-JM-ADM-001_管理员有效登录基准", 200, 0, 0.0, 1.1250000000000007, 0, 3, 1.0, 2.0, 2.0, 2.0, 833.3333333333334, 142.50081380208334, 245.55257161458334], "isController": false}, {"data": ["TC-JM-ADM-003_管理员常规并发有效登录", 2000, 0, 0.0, 11.470000000000022, 4, 17, 12.0, 14.0, 14.0, 15.990000000000009, 1718.213058419244, 294.4788981958763, 505.84930734536084], "isController": false}, {"data": ["TC-JM-ADM-005_管理端峰值压力有效登录", 5000, 0, 0.0, 27.949199999999962, 2, 68, 27.0, 33.0, 36.0, 43.0, 1770.5382436260625, 303.4467399964589, 521.2540667050283], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": []}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 18350, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
