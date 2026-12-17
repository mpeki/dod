import { useTranslation } from "react-i18next";
import ReactFlagsSelect from "react-flags-select";
import classes from "./LanguageSwitcher.module.css";

const LanguageSwitcher = () => {
  const { i18n } = useTranslation("tabs");
  const selected = i18n.resolvedLanguage === "da" ? "DK" : "GB";

  return (
    <div className={classes.languageSwitcher}>
      <ReactFlagsSelect
        countries={["GB", "DK"]}
        showSelectedLabel={false}
        selected={selected}
        onSelect={(code) => void i18n.changeLanguage(code === "DK" ? "da" : "en")}
        selectedSize={14}
        fullWidth={false}
        showOptionLabel={false}
      />
    </div>
  );
};

export default LanguageSwitcher;
