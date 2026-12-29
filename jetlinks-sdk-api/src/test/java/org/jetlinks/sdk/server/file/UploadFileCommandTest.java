package org.jetlinks.sdk.server.file;

import io.netty.buffer.ByteBuf;
import org.jetlinks.core.command.CommandSupport;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;
import reactor.test.publisher.PublisherProbe;

import java.io.ObjectStreamClass;

import static org.junit.jupiter.api.Assertions.*;

class UploadFileCommandTest {

    @Test
    void preservesLegacyStreamUploadSerialVersion() {
        assertEquals(8879739080613976580L, ObjectStreamClass.lookup(StreamUploadFileCommand.class).getSerialVersionUID());
    }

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
    void uploadPolicyDoesNotAuthorizeAReplacementStream() {
        var replacement = PublisherProbe.<ByteBuf>empty();
        var service = CommandSupport.create(StreamUploadFileCommand::new, command ->
            command.claimManagedUpload().flatMapMany(accepted -> {
                assertTrue(accepted);
                command.withStream(replacement.flux());
                return command.stream().thenMany(Flux.just(new FileInfo()));
            }));

        StepVerifier.create(StreamUploadFileCommand.execute(service, Flux.empty(),
            command -> command.withFileName("wave.bin").withFileManagedRead(true)))
            .verifyError(IllegalStateException.class);
        replacement.assertWasNotSubscribed();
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
