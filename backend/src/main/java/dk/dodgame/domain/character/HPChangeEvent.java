package dk.dodgame.domain.character;

import dk.dodgame.domain.character.model.DODCharacter;

/** Published synchronously after changing HP on a managed character. */
public record HPChangeEvent(DODCharacter character) {}
