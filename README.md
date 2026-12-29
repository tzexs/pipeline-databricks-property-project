# Real estate lakehouse on Azure Databricks

Takes a raw JSON export of property listings and turns it into a clean, flat table for BI,
using Delta Lake, Scala notebooks and Azure Data Factory.

```mermaid
flowchart LR
  J[Raw JSON<br/>nested listings] --> B[(Bronze)]
  B -- bronze_to_silver --> S[(Silver<br/>Delta)]
  S -- silver_to_gold --> G[(Gold<br/>Delta)]
  G --> BI[BI]
  ADF[Azure Data Factory<br/>hourly trigger] -. orchestrates .-> B
  ADF -.-> S
```

![Azure architecture](https://github.com/tzexs/pipeline-databricks-property-project/assets/102391213/f721ec3b-aff2-43fe-a326-6df019d862ae)

## What each layer does

| Layer | Content |
| --- | --- |
| Bronze | The JSON as received |
| Silver | One row per listing. Photos and **advertiser data are dropped**, along with rows without an id and duplicates |
| Gold | Listing and address fields flattened into top-level columns |

## Design choices

- **Logic is separate from I/O.** `notebooks/transformations.scala` holds pure functions; the
  other two notebooks only read, call them and write. That is what makes them testable.
- **Safe to re-run.** Each step overwrites its table, so a retry gives the same result.
- **Nothing hard-coded.** The lake path and notebook folder are pipeline parameters.

## Test it locally

No Databricks needed, only Java 17 and Python:

```bash
pip install pyspark==3.5.3
spark-shell --master "local[1]" -I notebooks/transformations.scala -I tests/transformations_test.scala
```

## Deploy

1. Import `notebooks/` into the workspace and mount the data lake at `/mnt/data`.
2. Upload the raw file to `bronze/dados_brutos_imoveis.json`.
3. Connect a Data Factory to this repository and fill in the placeholders in
   `linkedService/databricks_datafactory_link.json`. Its managed identity needs access to the workspace.
4. Set `notebooks_root` to where you imported the notebooks. The trigger is committed as stopped.

The dataset is not included. Its field names are in Portuguese, as in the source.
