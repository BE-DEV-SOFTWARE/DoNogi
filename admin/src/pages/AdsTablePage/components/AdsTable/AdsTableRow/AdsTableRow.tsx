import { AdDTO } from "@/api/types";
import { TableCell, TableRow } from "@/components/Table/Table";
import { AdModal } from "../../AdModal/AdModal";
import styles from "./AdsTableRow.module.css";
import { AdType } from "@/helpers/enums";
import { Tag } from "@/components/Tag/Tag";

type AdsTableRowProps = AdDTO;

export const AdsTableRow = (props: AdsTableRowProps) => {
  return (
    <TableRow className="p-3">
      <TableCell className="font-bold text-(--brown-dark)">
        <p>ID: {props.id}</p>
      </TableCell>
      <TableCell>
        <p className={styles.textGradient}>
          {props.author?.email || "MISSING"}
        </p>
      </TableCell>
      <TableCell>
        <p>{props.isVerified ? "Published" : "Waiting for validation"}</p>
      </TableCell>
      <TableCell>
        {props.adType === AdType.LostMyPet ? <Tag text="pet" /> : null}
        {props.adType === AdType.FoundAPet ? <Tag text="owner" /> : null}
      </TableCell>
      <TableCell>
        <AdModal {...props} />
      </TableCell>
    </TableRow>
  );
};
