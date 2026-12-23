# Nutritales

*Learn Nutrition. Grow Strong. End Hunger.*

Nutritales is a console RPG about nutrition and food security, inspired by **UN SDG 2: Zero Hunger**. You lead a party of four through five regions, fighting monsters, crafting food and completing quests while learning about nutrition along the way.

Built in plain Java with no frameworks, as an Object-Oriented Programming project at Universitas Ciputra Surabaya. The in-game text is mostly in Indonesian.

## Features

- **Battle and exploration:** turn-based combat, bosses, map travel and waypoints
- **Quests:** 25 main quests across 5 regions, plus side quests
- **Progression:** levelling, class tree and unlockable skills
- **Items:** shop, crafting, forging, gacha, inventory and vault
- **Nutrition mini-games:** a quiz with 20 questions, and a budgeting game about feeding a village in crisis
- **Encyclopedia:** in-game reference for items, monsters and locations
- **Accounts and saves:** register, log in and continue from a save file; passwords are stored as salted PBKDF2 hashes
- **Music:** five original tracks

### Content

| Type | Count |
|---|---|
| Monsters | 122 |
| Consumables | 132 |
| Crafting recipes | 132 |
| Weapons | 70 |
| Armor | 70 |
| Accessories | 30 |

## OOP concepts

| Concept | Where it is used |
|---|---|
| Abstraction | `GameCharacter`, `Item`, `Equipment`, `Quest`, `MiniGame` |
| Inheritance | `PlayerCharacter` and `Monster` extend `GameCharacter`; `Weapon`, `Armor` and `Accessory` extend `Equipment` |
| Polymorphism | Each mini-game overrides `startGame()`; each class has its own `Skill` |
| Interfaces | `Skill`, `IConsumable`, `IEquippable` |
| Composition | `AccountProfile` holds the party, inventory and quest tracker |

## Run it

Requires a JDK. The simplest way is to open the project in IntelliJ IDEA and run `src/main/Main.java`.

Keep the project root as the working directory, because accounts, saves and music are loaded from paths under `src/`. Use a terminal that supports UTF-8 and ANSI colours.

## Project structure

```
src/
├── main/        entry point, menus and login
├── models/      characters, items, quests, locations, accounts
├── systems/     battle, crafting, gacha, shop, map, quests, saves
├── minigames/   nutrition quiz and budgeting game
├── DummyData/   game content
└── enums/       shared types
```

Full technical notes (in Indonesian): [DOCUMENTATION.md](DOCUMENTATION.md)

## Author

[Ezekiel Reuben Kandoko](https://www.linkedin.com/in/ezekiel-reuben-kandoko-95a87537a/)
