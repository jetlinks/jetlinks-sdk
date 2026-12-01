package org.jetlinks.sdk.server.file;

import lombok.Getter;
import lombok.Setter;
import org.jetlinks.core.utils.SerializeUtils;

import java.io.*;

@Getter
@Setter
public class FileInfo implements Externalizable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;

    private String name;

    private long length;

    private String md5;

    private String sha256;

    private String accessUrl;

    private String bizType;

    private String bizId;

    /**
     * 文件内容确认删除的毫秒时间戳；元数据可以继续保留。
     */
    private Long fileDeletedTime;

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeUTF(Version.version_2);
        out.writeUTF(id);
        out.writeLong(length);
        SerializeUtils.writeNullableUTF(name, out);
        SerializeUtils.writeNullableUTF(accessUrl, out);
        SerializeUtils.writeNullableUTF(md5, out);
        SerializeUtils.writeNullableUTF(sha256, out);
        SerializeUtils.writeNullableUTF(bizType, out);
        SerializeUtils.writeNullableUTF(bizId, out);
        SerializeUtils.writeObject(fileDeletedTime, out);
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        String first = in.readUTF();
        boolean version2 = Version.version_2.equals(first);
        id = version2 ? in.readUTF() : first;
        length = in.readLong();
        name = SerializeUtils.readNullableUTF(in);
        accessUrl = SerializeUtils.readNullableUTF(in);
        md5 = SerializeUtils.readNullableUTF(in);
        sha256 = SerializeUtils.readNullableUTF(in);
        bizType = null;
        bizId = null;
        fileDeletedTime = null;
        if (version2) {
            bizType = SerializeUtils.readNullableUTF(in);
            bizId = SerializeUtils.readNullableUTF(in);
            fileDeletedTime = (Long) SerializeUtils.readObject(in);
        }
    }

    interface Version {
        // 以 NUL 开头，避免与旧布局中的文件 ID 混淆。
        String version_2 = "\0file-info-v2";
    }
}
