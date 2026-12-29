// Databricks notebook source
// MAGIC %md
// MAGIC Pure transformations, with no paths and no writes, so they can be tested outside Databricks.

// COMMAND ----------

import org.apache.spark.sql.DataFrame
import org.apache.spark.sql.functions.col

/** One row per listing. Drops photos and advertiser data, rows without an id, and duplicates. */
def toSilver(bronze: DataFrame): DataFrame = {
  bronze
    .drop("imagens", "usuario")
    .withColumn("id", col("anuncio.id"))
    .filter(col("id").isNotNull)
    .dropDuplicates("id")
}

/** Flat table for BI: listing and address fields become top-level columns. */
def toGold(silver: DataFrame): DataFrame = {
  silver
    .select("anuncio.*", "anuncio.endereco.*")
    .drop("caracteristicas", "endereco")
}
