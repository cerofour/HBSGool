package pe.edu.utp.dwi.HBSGool.jira.dto;

import java.util.List;

/**
 * Catálogo de opciones válidas e IDs de request types expuesto para los formularios de Angular.
 */
public record JiraCatalogOptionsResponse(
        String serviceDeskId,
        RequestTypeIds requestTypes,
        List<OptionItem> modulosAfectados,
        List<OptionItem> urgencias,
        List<OptionItem> impactos,
        List<OptionItem> prioridadesCambio,
        List<OptionItem> razonesCambio
) {
    public record RequestTypeIds(
            String incident,
            String change,
            String continuity
    ) {
    }

    public record OptionItem(
            String code,
            String id,
            String label
    ) {
    }
}
