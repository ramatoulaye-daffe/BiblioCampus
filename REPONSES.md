
# Partie 2 — Exceptions

## Exercice 2.3 — Propagation des exceptions

### Cas 1 : a(5)

```text
finally de b
résultat = 2
fin de a(5)
```

### Cas 2 : a(-1)

```text
finally de b
a capture : x négatif
fin de a(-1)
```

### Cas 3 : a(0)

```text
finally de b
```

Une ArithmeticException est ensuite déclenchée et remonte jusqu'au programme principal.

`fin de a(0)` et `fin du main` ne sont pas affichés.
