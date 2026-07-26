package ust.servicetool.service.root.domain.history;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@EqualsAndHashCode
public class HistoryChangeItem {

    private String fieldName;
    private JsonNode oldValue;
    private JsonNode newValue;
    private JsonNode elementsAdded;
    private JsonNode elementsRemoved;
}
