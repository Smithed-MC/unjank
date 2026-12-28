![modloader: fabric](https://img.shields.io/badge/modloader-fabric-dbd0b4)
![enviroment: server and client](https://img.shields.io/badge/environment-client%20and%20server-b01fe0)

# Unjank


> A set of QoL improvements, designed for datapacks.

## Client-side Features

### Force close a GUI screen
Pressing `Alt+Escape` while in a screen/dialog, will force it to close.

> Access the config via `config/unjank.json` or [Mod Menu](https://modrinth.com/mod/modmenu)


### Disable Focus Border (default = `True`)

Disables the white outline around text elements in dialogs.

> Disable Focus Border = `False`
![](./assets/screenshots/disabled_focus_border_off.png)

> Disable Focus Border = `True`
![](./assets/screenshots/disabled_focus_border_on.png)

### Disable Warning Box (default = `True`)

Disables the warning box on custom dialogs.

> Disable Warning Box = `False`
![](./assets/screenshots/disabled_warning_box_off.png)

> Disable Warning Box = `True`
![](./assets/screenshots/disabled_warning_box_on.png)

### Disable Command Warning Screen (default = `True`)

Disables the warning screen when running commands of op-level 1+.

> Disable Command Warning Screen = `False`
![](./assets/screenshots/disabled_command_warning_off.gif)

> Disable Command Warning Screen = `True`
![](./assets/screenshots/disabled_command_warning_on.gif)

### Disable Experimental Features Warning Screen (default = `True`)

Disables the warning screen when opening a world that uses experimental features.

## Server-side Features

### `/unjank gamerule send_trigger_feedback` (default = `sourceAndOps`)

Controls the feedback of the `/trigger` command directly.

Possible values:

`disabled`: No command feedback shown to any player.

`sourceOnly`: Command feedback only show to the player that ran it.

`sourceAndOps`: Command feedback shown to the player that ran it *and* operators.

---

### `/unjank gamerule broadcast_macro_failure` (default = `false`)

If enabled, macros that fail to be instantiated will be broadcast to *all* operators on the server.

---

### `/unjank gamerule log_macro_failure` (default = `false`)

If enabled, macros that fail to be instantiated will be logged in the game's output log.

---

### Disabled rate limit for `/trigger`

Unopped players will no longer be kicked for spamming when using `/trigger`.

---

### Custom Creative Mode Tabs

Unjank provides datapacks with the ability of adding items to the creative mode menu. This is done through 2 new resource types:

- **Item Source**: Where to get the item data from
- **Creative Tab**: The display settings for the tab

#### Item Source (`unjank/item_source`)

There are currently 4 source types:

`unjank:item` is a basic item template, same format as a recipe output

```json
{
  "type": "unjank:item",
  "item": {
    "id": "<item_id>",
    "components": {
      <map of components>
    }
  },
  "after": {
    "items": <id/tag/list>,
    "components": {
      <map of components>
    },
    "predicates": {
      <map of predicates>
    }
  },
  "operator": <operator only? true/false>
}
```
**Example**
```json
{
  "type": "unjank:item",
  "item": {
    "id": "minecraft:poisonous_potato",
    "components": {
      "minecraft:item_name": "NOT Poisonous Potato"
    }
  }
}
```
---
`unjank:loot` uses the first output of a loot table

```json
{
  "type": "unjank:loot",
  "loot": "<loot table location>",
  "after": {
    "items": <id/tag/list>,
    "components": {
      <map of components>
    },
    "predicates": {
      <map of predicates>
    }
  },
  "operator": <operator only? true/false>
}
```

**Example:**
```json
{
  "type": "unjank:loot",
  "loot": "namespace:items/my_loot_table"
}
```
---
`unjank:tag` uses every item in an item tag

```json
{
  "type": "unjank:tag",
  "tag": "<item tag location>",
  "after": {
    "items": <id/tag/list>,
    "components": {
      <map of components>
    },
    "predicates": {
      <map of predicates>
    }
  },
  "operator": <operator only? true/false>
}
```

**Example:**
```json
{
  "type": "unjank:tag",
  "tag": "minecraft:logs"
}
```
---
`unjank:group` allows you to reference multiple item sources

```json
{
  "type": "unjank:group",
  "items": <id/tag/list of item sources>,
  "after": {
    "items": <id/tag/list>,
    "components": {
      <map of components>
    },
    "predicates": {
      <map of predicates>
    }
  },
  "operator": <operator only? true/false>
}
```

**Example:**

```json
{
  "type": "unjank:group",
  "items": [
    {
      "type": "unjank:item",
      "item": {
        "id": "minecraft:poisonous_potato"
      }
    },
    {
      "type": "unjank:loot",
      "loot": "namespace:items/my_loot_table"
    },
    {
      "type": "unjank:group",
      "items": [
        ...
      ]
    }
  ]
}
```

Group's are even more powerful when combined with the following two fields, common to all item sources:

`after` - An item predicate, used to place an item source after another item in the menu (see the section on adding to a vanilla tab)

`operator` - An item only shown to operators
<hr/>
#### Creative Tab (`unjank/creative_tab`)

The creative tab allows you to add a unique tab to the creative mode inventory.

```json
{
  "icon": {
    "id": "minecraft:diamond",
    "components": {}
  },
  "title": "I'm a text component!",
  "items": [
    <item sources>
  ]
}
```

##### Adding to an existing tab

All vanilla tabs can be extended with the following setup:

An item source tab placed at `minecraft:tags/unjank/item_source/<id>.json`, valid ids below:
- `building_blocks`
- `colored_blocks`
- `natural_blocks`
- `functional_blocks`
- `redstone_blocks`
- `tools_and_utilities`
- `combat`
- `food_and_drinks`
- `ingredients`
- `spawn_eggs`
- `op_blocks`

Within that tag you can reference one of your own item sources, ex. 
`minecraft:tags/unjank/item_source/building_blocks.json`
```json
{
  "values": [
    "example:my_source"
  ]
}
```

`example:unjank/item_source/my_source`
```json
{
  "type": "unjank:group",
  "items": [
    {
      "type": "unjank:item",
      "item": {
        "id": "minecraft:poisonous_potato"
      }
    }
  ],
  "after": {
    "items": "minecraft:oak_log"
  }
}
```

### JEI Support
Items in a Creative Tab will automatically be added to JEI. Any vanilla recipes that match exactly will show when inspecting the recipes of the item.

You can also register your own custom recipe categories and recipes for any custom crafting solutions you have.

#### Recipe Category

```json
{
  "menu_type": <any menu type, optional>,
  "title": <text component>,
  "icon": <id/inline item source>,
  "workstations": <id/tag/inline item source>,
  "background": {
    "texture": <path to texture>,
    "texture_width": <width of texture>,
    "texture_height": <height of texture>,
    "u": <u component of uv>,
    "v": <v component of uv>,
    "width": <width of texture to use>,
    "height": <height of texture to use>
  },
  "slots": {
    "<name of slot>": {
      "role": <input/output>,
      "x": <x coordinate of slot>,
      "y": <y coordinate of slot>,
      "slot": <slot number in vanilla container, optional>
    }
  }
}
```

> For a block entity to be treated as the workstation, it must have `components."minecraft:custom_data".unjank.container_id` set to the ID of the recipe category.

Valid menu types:
- `minecraft:hopper`
- `minecraft:furnace`
- `minecraft:blast_furnace`
- `minecraft:smoker`
- `minecraft:generic_3x3`
- `minecraft:generic_9x3`
- `minecraft:shulker_box`
- `minecraft:generic_9x6`

Diagram of background properties
![](./assets/background_params.png)

**Example:**
```json
{
  "menu_type": "minecraft:hopper",
  "title": {"translate": "item.cnk.cooking_pot"},
  "icon": "cnk:cooking_pot",
  "workstations": [
    "cnk:cooking_pot",
    "cnk:stove"
  ],
  "background": {
    "texture": "minecraft:textures/gui/container/hopper.png",
    "u": 38,
    "v": 14,
    "width": 134,
    "height": 28,
    "texture_width": 256,
    "texture_height": 256
  },
  "slots": {
    "container.0": {
      "role": "input",
      "x": 6,
      "y": 6,
      "slot": 0
    },
    "container.1": {
      "role": "input",
      "x": 24,
      "y": 6,
      "slot": 0
    },
    "container.2": {
      "role": "input",
      "x": 42,
      "y": 6,
      "slot": 0
    },
    "container.3": {
      "role": "input",
      "x": 60,
      "y": 6,
      "slot": 0
    },
    "container.4": {
      "role": "input",
      "x": 78,
      "y": 6,
      "slot": 0
    },
    "result": {
      "role": "output",
      "x": 116,
      "y": 6
    }
  }
}
```

![](./assets/screenshots/example_recipe_category.png)

### Recipe
Recipes are basic templates, each slot can have an item(s) that are displayed visually, and an optional predicate that does more dynamic matching.

```json
{
  "category": <path to category>,
  "slots": {
    "<name of slot>": {
      "source": <id/tag/inline item source>,
      "match": {
        "items": <id/list/tag of items>,
        "components": <exact match components>,
        "predicates": <component predicates>
      },
      "count": <number of items, optional>
    }
  }
}
```

**Example:**
```json
{
  "category": "cnk:cooking_pot",
  "slots": {
    "container.0": {
      "source": {
        "type": "unjank:item",
        "item": {
          "id": "minecraft:apple"
        }
      }
    },
    "container.1": {
      "source": {
        "type": "unjank:loot",
        "loot": "cnk:food/dough"
      }
    },
    "container.2": {
      "source": {
        "type": "unjank:item",
        "item": {
          "id": "minecraft:sugar"
        }
      }
    },
    "result": {
      "source": {
        "type": "unjank:loot",
        "loot": "cnk:food/psys_explosive_apple_pie"
      }
    }
  }
}
```

If everything is configured properly, when you're inside the specified block entity and look at the recipe, you should see something along the lines of:
![](./assets/screenshots/example_recipe_category.png)

If not, double check that all your slots have at-least one item in `source`, otherwise they won't appear in the menu. Also make sure that the block's custom_data matches the recipe category, as mentioned in the previous section.


