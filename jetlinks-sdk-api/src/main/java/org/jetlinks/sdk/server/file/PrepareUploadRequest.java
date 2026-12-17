package org.jetlinks.sdk.server.file;

import lombok.Getter;
import lombok.Setter;
import org.hswebframework.web.bean.FastBeanCopier;
import org.jetlinks.core.utils.SerializeUtils;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.util.HashMap;
import java.util.Map;

/**
 * @author gyl
 * @since 2.3
 */
@Getter
@Setter
public class PrepareUploadRequest implements Externalizable {
    private static final long serialVersionUID = 1L;

    private String name;
    private long length;
    private String md5;
    private String sha256;
    private long createTime;

    private String bizType;

    private String bizId;

    private String[] fileOptions;

    public Map<String, Object> toMap() {
        return FastBeanCopier.copy(this, HashMap::new);
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeUTF(Version.version_2);
        out.writeUTF(name);
        out.writeLong(length);
        SerializeUtils.writeNullableUTF(md5, out);
        SerializeUtils.writeNullableUTF(sha256, out);
        out.writeLong(createTime);
        SerializeUtils.writeNullableUTF(bizType, out);
        SerializeUtils.writeNullableUTF(bizId, out);
        out.writeInt(fileOptions == null ? -1 : fileOptions.length);
        if (fileOptions != null) {
            for (String option : fileOptions) {
                out.writeUTF(option);
            }
        }
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        String first = in.readUTF();
        boolean version2 = Version.version_2.equals(first);
        name = version2 ? in.readUTF() : first;
        length = in.readLong();
        md5 = SerializeUtils.readNullableUTF(in);
        sha256 = SerializeUtils.readNullableUTF(in);
        createTime = in.readLong();
        bizType = null;
        bizId = null;
        fileOptions = null;
        if (version2) {
            bizType = SerializeUtils.readNullableUTF(in);
            bizId = SerializeUtils.readNullableUTF(in);
            int count = in.readInt();
            if (count >= 0) {
                fileOptions = new String[count];
                for (int i = 0; i < count; i++) {
                    fileOptions[i] = in.readUTF();
                }
            }
        }
    }

    interface Version {
        // 以 NUL 开头，避免与旧布局中的文件名混淆。
        String version_2 = "\0prepare-upload-v2";
    }
}
