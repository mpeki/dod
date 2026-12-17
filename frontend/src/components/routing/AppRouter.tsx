import { BrowserRouter, StaticRouter, useNavigate } from "react-router-dom";
import { KeyboardShortcutProvider } from "../KeyboardShortcutProvider";
import { ReactNode } from "react";

const GlobalShortcuts = ({ children }: { children?: ReactNode }) => {
  const navigate = useNavigate();
  const globalShortcuts = [
    { key: "1", callback: () => navigate("/home") },
    { key: "2", callback: () => navigate("/characters") },
    { key: "3", callback: () => navigate("/city") },
    { key: "4", callback: () => navigate("/wilderness") },
    { key: "5", callback: () => navigate("/combat") },
    { key: "6", callback: () => navigate("/settings") }
  ];

  return (
    <KeyboardShortcutProvider shortcuts={globalShortcuts}>
      {children}
    </KeyboardShortcutProvider>
  );
};

export const AppRouter = (props: { children?: ReactNode }) => {
  const { children } = props;
  if (typeof window === "undefined") {
    return <StaticRouter location="/home">{children}</StaticRouter>;

  }

  return (
    <BrowserRouter basename={new URL(document.baseURI).pathname}>
      <GlobalShortcuts>
        {children}
      </GlobalShortcuts>
    </BrowserRouter>
  );

};
