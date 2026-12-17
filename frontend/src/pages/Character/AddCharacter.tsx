import classes from "./AddCharacter.module.css";
import { CreateCharacterForm } from "./CreateCharacterForm";
import { KeyboardShortcutProvider } from "../../components/KeyboardShortcutProvider";
import { useTranslation } from "react-i18next";

interface IProps {
  onConfirm: any;
  fetchCharactersHandler: any;
}

export const AddCharacter = ({ onConfirm, fetchCharactersHandler }: IProps) => {

  const shortcut = [{ key: "Escape", callback: () => onConfirm() }];
  const { t } = useTranslation("char");



  return (
    <KeyboardShortcutProvider shortcuts={shortcut}>
      <div>
        <div className={classes.backdrop} onClick={onConfirm}></div>
        <div className={classes.modal} role="dialog" aria-modal="true" aria-labelledby="create-character-title">
          <header className={classes.header}>
            <h2 id="create-character-title">{t('new.create.title')}</h2>
          </header>
          <div className={classes.content}>
            <CreateCharacterForm fetchCharactersHandler={fetchCharactersHandler} onConfirm={onConfirm} />
          </div>
          <footer className={classes.actions}>
          </footer>
        </div>
      </div>
    </KeyboardShortcutProvider>
  );};
