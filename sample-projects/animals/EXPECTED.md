# Expected result for the `animals` sample

Use this to check the parser (role 2) and the relationship resolver (role 3).

## Classes
| Class | Kind | Parent | Interfaces |
|---|---|---|---|
| zoo.Animal | ABSTRACT_CLASS | none | none |
| zoo.Pet | INTERFACE | none | none |
| zoo.Dog | CLASS | Animal | Pet |
| zoo.Owner | CLASS | none | none |
| zoo.Food | CLASS | none | none |

## Relationships
| From | To | Type | Note |
|---|---|---|---|
| zoo.Dog | zoo.Animal | INHERITANCE | |
| zoo.Dog | zoo.Pet | REALIZATION | |
| zoo.Dog | zoo.Owner | ASSOCIATION | field `owner` |
| zoo.Owner | zoo.Dog | ASSOCIATION | field `dogs`, multiplicity `*` |
| zoo.Dog | zoo.Food | DEPENDENCY | method parameter of `eat` |
| zoo.Owner | zoo.Dog | (no extra DEPENDENCY) | `adopt(Dog)` is already covered by the association |

`String`, `List` and `ArrayList` are not part of the project, so no arrows to them.
