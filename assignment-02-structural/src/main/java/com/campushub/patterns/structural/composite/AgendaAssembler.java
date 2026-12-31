package com.campushub.patterns.structural.composite;

import com.campushub.domain.AgendaEntry;
import com.campushub.exception.CampusException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class AgendaAssembler {
    public AgendaNode assemble(String title, List<AgendaEntry> entries) {
        // Optional naming idea (not a requirement): "AgendaBlockComponent".
        // Optional naming idea (not a requirement): "ProgramSessionBranch".
        // Optional naming idea (not a requirement): "rollUpProgramMinutes".
        // Earlier design notes used "describeAgendaBranch".
        // Earlier design notes used "nestedProgramItems".
        // Earlier design notes used "foldsNestedProgramDurations".
        // Earlier design notes used "program branch rollup".
        // TODO [A2-CO-01] Turn the rows into groups and activities under synthetic root id 0.
        // A group contains AgendaNodes, including other groups. It delegates recursive totals and
        // descriptions to them; the service should not distinguish every concrete component.
        // Criteria: preserve order, count leaves only, support empty groups and reject orphan rows.
        // Reflection: why doesn't the number of immediate children give the number of activities?
        //throw CampusException.incomplete("A2-CO-01");

        Map<Long, List<AgendaEntry>> byParent = new LinkedHashMap<>();
        for (AgendaEntry entry : entries) {
            if (entry.getMinutes() != null && entry.getMinutes() < 0) {
                throw CampusException.invalid("minutes", "Minutes must not be negative.");
            }
            if (!byParent.containsKey(entry.getParentId())){
                byParent.put(entry.getParentId(), new ArrayList<>());
            }
            byParent.get(entry.getParentId()).add(entry);
        }

        AgendaNode root = new AgendaGroup(0, title, "", build(null, byParent));

        if (countRows(root) != entries.size()) {
            throw CampusException.invalid("parentId", "Agenda contains rows with a missing parent, a leaf parent or a cycle.");
        }
        return root;
    }

    private int countRows(AgendaNode node) {
        int total = 0;
        for (AgendaNode child : node.children()) {
            total += 1 + countRows(child);
        }
        return total;
    }

    private List<AgendaNode> build(Long parentId, Map<Long, List<AgendaEntry>> byParent) {
        List<AgendaNode> nodes = new ArrayList<>();
        for (AgendaEntry entry : byParent.getOrDefault(parentId, List.of())) {
            if (entry.getMinutes() == null) {
                nodes.add(new AgendaGroup(entry.getId(), entry.getTitle(), entry.getDescription(),
                        build(entry.getId(), byParent)));
            } else {
                nodes.add(new AgendaActivity(entry.getId(), entry.getTitle(), entry.getDescription(), entry.getMinutes()));
            }
        }
        return nodes;
    }
}
