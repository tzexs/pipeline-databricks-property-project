// Databricks notebook source
// MAGIC %run ./transformations

// COMMAND ----------

dbutils.widgets.text("base_path", "dbfs:/mnt/data")
val basePath = dbutils.widgets.get("base_path")

// COMMAND ----------

val silver = spark.read.format("delta").load(s"$basePath/silver/real_estate_listings")

toGold(silver)
  .write
  .format("delta")
  .mode("overwrite")
  .option("overwriteSchema", "true")
  .save(s"$basePath/gold/real_estate_listings")
