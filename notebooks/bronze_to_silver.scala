// Databricks notebook source
// MAGIC %run ./transformations

// COMMAND ----------

dbutils.widgets.text("base_path", "dbfs:/mnt/data")
val basePath = dbutils.widgets.get("base_path")

// COMMAND ----------

val bronze = spark.read.json(s"$basePath/bronze/dados_brutos_imoveis.json")

toSilver(bronze)
  .write
  .format("delta")
  .mode("overwrite")
  .option("overwriteSchema", "true")
  .save(s"$basePath/silver/real_estate_listings")
