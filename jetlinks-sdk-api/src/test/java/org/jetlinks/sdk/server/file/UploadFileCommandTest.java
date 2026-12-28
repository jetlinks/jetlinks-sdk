package org.jetlinks.sdk.server.file;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UploadFileCommandTest {

    @Test
    void requiresBothFileRangeParameters() {
        var command = new ReadManagedFileRangeCommand();
        assertThrows(IllegalArgumentException.class, command::getPosition);
        assertThrows(IllegalArgumentException.class, command::getLength);
        command.with("position", 0L).with("length", 1L);
        assertEquals(0L, command.getPosition());
        assertEquals(1L, command.getLength());
    }

    @Test
    void rejectsInvalidManagedReadFlag() {
        var command = new StreamUploadFileCommand();
        assertFalse(command.isFileManagedRead());
        assertTrue(command.withFileManagedRead(true).isFileManagedRead());
        assertFalse(command.withFileManagedRead(false).isFileManagedRead());
        assertThrows(IllegalArgumentException.class, () -> command.with("fileManagedRead", null).isFileManagedRead());
        assertThrows(IllegalArgumentException.class, () -> command.with("fileManagedRead", "true").isFileManagedRead());
    }
}
