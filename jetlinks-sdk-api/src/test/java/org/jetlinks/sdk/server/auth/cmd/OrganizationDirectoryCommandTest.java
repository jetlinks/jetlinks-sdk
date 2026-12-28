package org.jetlinks.sdk.server.auth.cmd;

import org.jetlinks.sdk.server.auth.OrganizationPositionInfo;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrganizationDirectoryCommandTest {
    @Test
    void relatedQuerySnapshotsItsRootsAndCanBeRebuilt() {
        var ids = new ArrayList<>(List.of("one", "two"));
        var command = new QueryRelatedOrganizationsCommand().withOrganizationIds(ids);
        ids.clear();
        var copy = new QueryRelatedOrganizationsCommand();
        copy.with(command.readable());
        assertEquals(List.of("one", "two"), copy.getOrganizationIds());
    }

    @Test
    void rebuildsTypedPositionFromSerializedResponse() {
        var data = Map.of("id", "p1", "name", "维修", "orgId", "organization");
        var position = assertInstanceOf(OrganizationPositionInfo.class,
            new QueryOrganizationPositionsCommand().createResponseData(data));
        assertEquals("p1", position.getId());
        assertEquals("维修", position.getName());
        assertEquals("organization", position.getOrgId());
        assertEquals("organization", new QueryRelatedOrganizationsCommand().createResponseData("organization"));
    }

    @Test
    void positionQueryRequiresExplicitExpansion() {
        var command = new QueryOrganizationPositionsCommand();
        assertTrue(command.getOrganizationIds().isEmpty());
        assertFalse(command.isIncludeRelated());
        command.withOrganizationIds(List.of("root")).withIncludeRelated(true);
        var copy = new QueryOrganizationPositionsCommand();
        copy.with(command.readable());
        assertTrue(copy.isIncludeRelated());
        assertEquals(List.of("root"), copy.getOrganizationIds());
        copy.with("includeRelated", "true");
        assertFalse(copy.isIncludeRelated());
    }

    @Test
    void eligibilitySnapshotsCandidatesAndDoesNotReturnDirectoryObjects() {
        var command = new CheckOrganizationPositionEligibilityCommand();
        assertTrue(command.getOrganizationIds().isEmpty());
        assertTrue(command.getCandidates().isEmpty());
        var candidate = new CheckOrganizationPositionEligibilityCommand.Candidate("employee", "p");
        command.withOrganizationIds(List.of("org")).withCandidates(List.of(candidate));
        candidate.setPositionId("other");
        var copy = new CheckOrganizationPositionEligibilityCommand();
        copy.with(command.readable());
        assertEquals(List.of("org"), copy.getOrganizationIds());
        var expected = new CheckOrganizationPositionEligibilityCommand.Candidate("employee", "p");
        assertEquals(List.of(expected), copy.getCandidates());
        var row = Map.of("personId", "employee", "positionId", "p");
        copy.with("candidates", List.of(row));
        assertEquals(List.of(expected), copy.getCandidates());
        assertEquals(expected, copy.createResponseData(row));
    }
}
