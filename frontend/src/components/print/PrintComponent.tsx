import React, { useEffect, useRef, useState } from "react";
import { useReactToPrint } from "react-to-print";
import { showPrintInfoSnackbar, showWarningSnackbar } from "../../utils/DODSnackbars";
import { PrintButton } from "./PrintButton";

interface PrintComponentProps {
  component: React.ReactElement;
  handleClose: () => void;
}

export const PrintComponent: React.FC<PrintComponentProps> = ({ component, handleClose }) => {
  const contentRef = useRef<HTMLDivElement>(null);
  const [isPrinting, setIsPrinting] = useState(false);
  const handlePrint = useReactToPrint({
    contentRef,
    onBeforePrint: async () => { setIsPrinting(true); },
    onAfterPrint: () => {
      setIsPrinting(false);
      handleClose();
    },
    onPrintError: () => {
      setIsPrinting(false);
      showWarningSnackbar("Could not open the print preview.");
    },
  });

  useEffect(() => {
    showPrintInfoSnackbar(
      "Before printing, you can edit the character sheet.",
      handleClose,
      <PrintButton show={!isPrinting} onPrint={() => handlePrint()} />,
    );
  }, [handleClose, handlePrint, isPrinting]);

  return <div ref={contentRef}>{component}</div>;
};
