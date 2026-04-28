# Menu API Specification

**Base URL:** `https://menu.sinners.be/server.php`
**Protocol:** HTTPS
**Method:** POST
**Content-Type:** `application/json`

---

## Locations

| Value (send as-is) | Display Name |
| - | - |
| `Geel` | Geel |
| `Turnhout` | Turnhout |
| `Vorselaar` | Vorselaar |
| `Lier` | Lier |
| `Mechelen` | Mechelen |
| `De%20Nayer` | De Nayer |
| `Antwerpen` | Antwerpen |

---

## Request

```json
{
  "location": "<location_value>"
}
```

**Example:**

```json
{"location":"De%20Nayer"}
```

---

## Response

Returns a JSON array with one object:

```json
[
  {
    "items": {
      "<category_id>": {
        "Monday": {
          "ShortDescriptionNL": "string",
          "ShortDescriptionEN": "string",
          "Category": {
            "ID": "<category_id>",
            "NameNL": "string",
            "NameEN": "string"
          },
          "choiceGroups": []
        },
        "Tuesday": { ... },
        "Wednesday": { ... },
        "Thursday": { ... },
        "Friday": { ... }
      }
    },
    "categories": {
      "<category_id>": {
        "ID": "<category_id>",
        "NameNL": "string",
        "NameEN": "string"
      }
    },
    "startdate": "ISO8601 datetime",
    "enddate": "ISO8601 datetime",
    "weeknr": 18,
    "kitchen": {
      "Description": "string",
      "Campus": "string"
    }
  }
]
```

### Response Fields

| Field | Type | Description |
    | - | - | - |
| `items` | object | Category IDs → days → meal details |
| `categories` | object | Category ID → metadata (NameNL, NameEN) |
| `startdate` | string | ISO8601, start of menu week |
| `enddate` | string | ISO8601, end of menu week |
| `weeknr` | integer | Week number |
| `kitchen` | object | `{Description, Campus}` |

### Day Keys

`Monday`, `Tuesday`, `Wednesday`, `Thursday`, `Friday` (no entries for weekends)

### Meal Item Fields

| Field | Type | Description |
| - | - | - |
| `ShortDescriptionNL` | string | Dutch description |
| `ShortDescriptionEN` | string | English description |
| `Category` | object | Category info with NameNL / NameEN |
| `choiceGroups` | array | Always empty in observed data |

### Categories (from De Nayer example)

| ID | NameNL | NameEN |
| - | - | - |
| `e285952a-6689-4b3b-87b5-603c5ae19171` | Soep | Soup |
| `e8f7294e-f715-488f-97f6-43f20fdf3ac5` | Lunch van de dag | Lunch of the day |
| `f0c1c3be-d857-418b-a504-bcfa577bb276` | Suggestie menu | Suggestion menu |

---

## Error Handling

- HTTP 200 with valid JSON on success
- Empty `items` object if no menu for location
- Network errors on invalid location / server issues
