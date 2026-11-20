# update —— 基准之后的增量迁移

这里只放 `baseline/ql-cloud-ent-baseline.sql` 生成之后的结构变更。基准生成前的 364 份历史迁移已移到 `../archive/`，不再执行。

命名：`YYYYMMDD_描述_mysql.sql`

执行：`bash scripts/remote-apply-sql-envprod.sh <文件>`，按「文件名 + 内容 SHA-256」记入 `ql_sql_migration` 台账，重复执行自动跳过。

已执行过的迁移不要改内容，校验和守卫会拒绝并报错；需要修正请新建一个迁移文件。

生产跑完迁移后，用 `pwsh scripts/refresh-baseline-sql.ps1` 把基准同步到最新，之后这些文件可以移进 `../archive/`。

详见 [../数据库说明.md](../数据库说明.md)。
