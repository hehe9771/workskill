中金支付本地依赖说明
====================

中金（ZJZF）通道依赖源项目专有 JAR，需手动安装到本模块 lib 目录或本地 Maven 仓库后才能启用完整 SDK 能力。

来源目录（参考）：
  D:\dev\springboot-saas-project-new\springboot-saas-project\lib\

建议安装：
  cpcn-payment-api-2.6.4.2.jar
  SADK-*.jar / PKIBASE-*.jar / InstitutionTools-*.jar

安装示例：
  mvn install:install-file -Dfile=cpcn-payment-api-2.6.4.2.jar -DgroupId=com.cpcn -DartifactId=cpcn-payment-api -Dversion=2.6.4.2 -Dpackaging=jar

当前实现：
  ZjzfPayChannelHandler 通过 pay_plugin_config.plugin_config.pay_url 走 HTTP 网关适配层。
  未配置 pay_url 时会明确抛出安装/配置提示，不影响其他通道编译与运行。
