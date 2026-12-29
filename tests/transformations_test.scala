// Run from the repository root:
//   spark-shell --master "local[1]" -I notebooks/transformations.scala -I tests/transformations_test.scala

def check(name: String, condition: => Boolean): Unit = {
  val passed = scala.util.Try(condition).getOrElse(false)
  println(s"TEST ${if (passed) "ok" else "FAILED"} $name")
  if (!passed) System.exit(1)
}

val bronze = spark.read.json("tests/data/listings.json")
val silver = toSilver(bronze)
val gold = toGold(silver)

check("silver keeps one row per listing id", silver.collect().map(_.getAs[String]("id")).toSet == Set("a1", "a2") && silver.count() == 2)
check("silver drops photos and advertiser data", silver.columns.toSet == Set("anuncio", "id"))
check("gold is flat", gold.columns.toSet == Set("id", "tipo_unidade", "bairro", "cidade"))
check("gold keeps every silver row", gold.count() == silver.count())
check("gold maps address to its listing", gold.filter("id = 'a2'").head().getAs[String]("bairro") == "Jardim")

println("ALL TESTS PASSED")
System.exit(0)
