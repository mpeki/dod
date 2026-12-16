import styled from "styled-components";
import { TableRow } from "@mui/material";
import { styled as muiStyled } from "@mui/material/styles";

export const StyledTable = styled.div`
  color: ${(props) => props.theme.colors.text};

  .MuiTableRow-root {
    align-content: flex-start;  
  }
  .MuiTableCell-root {
    padding: 5px;
    padding-left: 10px;
    align-content: flex-start;
  }
`;

export const StyledTableRow = muiStyled(TableRow)(({ theme }) => ({
  '&:nth-of-type(odd)': {
    backgroundColor: theme.palette.action.hover,
  },
  // hide last border
  '&:last-child td, &:last-child th': {
    border: 0,
  },
}));
