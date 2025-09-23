#!/bin/sh

# 复制项目的文件到对应docker路径，便于一键生成镜像。
usage() {
	echo "Usage: sh copy.sh"
	exit 1
}


# copy sql
#echo "begin copy sql "
#cp ../sql/ry_20240529.sql ./mysql/db
#cp ../sql/ry_config_20231204.sql ./mysql/db

# copy html
#echo "begin copy html "
#cp -r ../ruoyi-ui/dist/** ./nginx/html/dist

# Clean up existing jar files
rm -rf ./yudao/gateway/jar/*.*
rm -rf ./yudao/member/jar/*.*
rm -rf ./yudao/system/jar/*.*
rm -rf ./yudao/infra/jar/*.*
rm -rf ./yudao/ai/jar/*.*
rm -rf ./yudao/bpm/jar/*.*
rm -rf ./yudao/crm/jar/*.*
rm -rf ./yudao/mp/jar/*.*
rm -rf ./yudao/pay/jar/*.*
rm -rf ./yudao/report/jar/*.*
rm -rf ./yudao/iot/jar/*.*
rm -rf ./yudao/erp/jar/*.*
rm -rf ./yudao/product/jar/*.*
rm -rf ./yudao/promotion/jar/*.*
rm -rf ./yudao/statistics/jar/*.*
rm -rf ./yudao/trade/jar/*.*
rm -rf ./yudao/takeout/jar/*.*


# Create missing jar directories if they don't exist
mkdir -p ./yudao/iot/jar
mkdir -p ./yudao/erp/jar
mkdir -p ./yudao/product/jar
mkdir -p ./yudao/promotion/jar
mkdir -p ./yudao/statistics/jar

# copy jar
echo "begin copy gateway "
cp -f ../../yudao-gateway/target/yudao-gateway.jar ./yudao/gateway/jar

echo "begin copy member "
cp -f ../../yudao-module-member/yudao-module-member-server/target/yudao-module-member-server.jar ./yudao/member/jar

echo "begin copy system "
cp -f ../../yudao-module-system/yudao-module-system-server/target/yudao-module-system-server.jar ./yudao/system/jar

echo "begin copy infra "
cp -f ../../yudao-module-infra/yudao-module-infra-server/target/yudao-module-infra-server.jar ./yudao/infra/jar

#echo "begin copy ai"
#cp -f ../../yudao-module-ai/yudao-module-ai-server/target/yudao-module-ai-server.jar ./yudao/ai/jar
#
#echo "begin copy bpm"
#cp -f ../../yudao-module-bpm/yudao-module-bpm-server/target/yudao-module-bpm-server.jar ./yudao/bpm/jar
#
#echo "begin copy crm"
#cp -f ../../yudao-module-crm/yudao-module-crm-server/target/yudao-module-crm-server.jar ./yudao/crm/jar

echo "begin copy mp"
cp -f ../../yudao-module-mp/yudao-module-mp-server/target/yudao-module-mp-server.jar ./yudao/mp/jar

#echo "begin copy report"
#cp -f ../../yudao-module-report/yudao-module-report-server/target/yudao-module-report-server.jar ./yudao/report/jar

echo "begin copy pay"
cp -f ../../yudao-module-pay/yudao-module-pay-server/target/yudao-module-pay-server.jar ./yudao/pay/jar

#echo "begin copy erp"
#cp -f ../../yudao-module-erp/yudao-module-erp-server/target/yudao-module-erp-server.jar ./yudao/erp/jar
#
#echo "begin copy iot"
#cp -f ../../yudao-module-iot/yudao-module-iot-server/target/yudao-module-iot-server.jar ./yudao/iot/jar
#
#echo "begin copy product"
#cp -f ../../yudao-module-mall/yudao-module-product-server/target/yudao-module-product-server.jar ./yudao/product/jar
#
#echo "begin copy promotion"
#cp -f ../../yudao-module-mall/yudao-module-promotion-server/target/yudao-module-promotion-server.jar ./yudao/promotion/jar
#
#echo "begin copy statistics"
#cp -f ../../yudao-module-mall/yudao-module-statistics-server/target/yudao-module-statistics-server.jar ./yudao/statistics/jar

echo "begin copy takeout"
cp -f ../../yudao-module-takeout/yudao-module-takeout-server/target/yudao-module-takeout-server.jar ./yudao/takeout/jar

echo "Copy process completed!"
