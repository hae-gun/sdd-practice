package dedup;

/** 중복 판정에 필요한 이메일이 비어 있을 때 던진다. (D11) */
public class MissingEmailException extends IllegalArgumentException {

    public MissingEmailException(String applicationId) {
        super("이메일이 비어 있는 지원 건입니다: id=" + applicationId);
    }
}
