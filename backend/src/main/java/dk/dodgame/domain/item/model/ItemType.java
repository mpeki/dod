package dk.dodgame.domain.item.model;

// Persisted as integer discriminators in item.item_type. Append new values only.
public enum ItemType {
  CONTAINER, PROJECTILE_WEAPON, THROWING_WEAPON, MELEE_WEAPON, PROJECTILE, COIN, ARMOR, POTION, EQUIPMENT;
}
