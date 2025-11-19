package kr.rsss.parking.iam.domain.global.commons.lang.tostring;

import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serial;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * {@code NoEscapeJsonToStringStyle} 클래스는 JSON 형식으로 객체의 문자열 표현을 생성하기 위한 {@link ToStringStyle} 구현체이다.
 * 이 클래스는 escape 없이 JSON 형식으로 출력되도록 스타일을 설정한다.
 * ({@code org.apache.commons.lang3.builder.ToStringStyle.JsonToStringStyle}를 참조했다.)
 * <p>
 * 이 스타일 클래스는 아래와 같은 JSON 출력을 생성하기 위해 Java 객체의 필드와 값을 문자열로 변환한다. 기본적으로 클래스 이름 또는 객체의 identity
 * hashcode는 출력되지 않으며, 필드는 콜론(`:`)과 쉼표(`,`)로 구분된다.
 * <p>
 * 이 클래스는 불변이며 싱글톤 인스턴스인 {@code NO_ESCAPE_JSON_STYLE}을 제공한다. JSON 출력에서 필드 이름을 항상 필수로 요구하며, 출력 시에는
 * 상세(full detail) 모드가 강제된다.
 * <p>
 * 기능의 주요 구성 요소: - JSON 콘텐츠 시작 및 종료 구분 문자: `{`, `}` - 배열 시작 및 종료 구분 문자: `[`, `]` - 필드 이름과 값 구분자: `:`
 * - 필드 간 구분자: `,` - 문자열 값을 JSON 형식에 맞게 처리 - 널 값 표현: `null`
 * <p>
 * 이 클래스는 엑세스 제어를 위해 private 생성자를 사용하며, 직렬화 중 다시 로드되는 경우 싱글톤 인스턴스를 반환하도록 설계되었다.
 * <p>
 * 제한: - 필드 이름은 null일 수 없다. - 상세(full detail) 값이 {@code true}가 아니면 예외를 발생시킨다.
 */
public final class NoEscapeJsonToStringStyle extends ToStringStyle {

    public static final NoEscapeJsonToStringStyle NO_ESCAPE_JSON_STYLE =
            new NoEscapeJsonToStringStyle();

    private static final String FIELD_NAME_QUOTE = "\"";

    private NoEscapeJsonToStringStyle() {
        this.setUseClassName(false);
        this.setUseIdentityHashCode(false);

        this.setContentStart("{");
        this.setContentEnd("}");

        this.setArrayStart("[");
        this.setArrayEnd("]");

        this.setFieldSeparator(",");
        this.setFieldNameValueSeparator(":");

        this.setNullText("null");

        this.setSummaryObjectStartText("\"<");
        this.setSummaryObjectEndText(">\"");

        this.setSizeStartText("\"<size=");
        this.setSizeEndText(">\"");
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final boolean[] array, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final byte[] array, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final char[] array, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final double[] array, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final float[] array, final Boolean fullDetail) {

        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final int[] array, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final long[] array, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final Object value, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, value, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final Object[] array, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    public void append(final StringBuffer buffer, final String fieldName,
                       final short[] array, final Boolean fullDetail) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        if (!isFullDetail(fullDetail)) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 fullDetail은 true여야 합니다.");
        }
        super.append(buffer, fieldName, array, fullDetail);
    }

    @Override
    protected void appendDetail(final StringBuffer buffer, final String fieldName,
                                final char value) {
        appendValueAsString(buffer, String.valueOf(value));
    }

    @Override
    protected void appendDetail(
            final StringBuffer buffer, final String fieldName, final Collection<?> coll) {
        if (coll != null && !coll.isEmpty()) {
            buffer.append(getArrayStart());
            int i = 0;
            for (final Object item : coll) {
                appendDetail(buffer, fieldName, i++, item);
            }
            buffer.append(getArrayEnd());
            return;
        }
        buffer.append(coll);
    }

    @Override
    protected void appendDetail(
            final StringBuffer buffer, final String fieldName, final Map<?, ?> map) {
        if (map != null && !map.isEmpty()) {
            buffer.append(getContentStart());
            boolean firstItem = true;
            for (final Map.Entry<?, ?> entry : map.entrySet()) {
                final String keyStr = Objects.toString(entry.getKey(), null);
                if (keyStr != null) {
                    if (firstItem) {
                        firstItem = false;
                    } else {
                        appendFieldEnd(buffer, keyStr);
                    }
                    appendFieldStart(buffer, keyStr);
                    final Object value = entry.getValue();
                    if (value == null) {
                        appendNullText(buffer, keyStr);
                    } else {
                        appendInternal(buffer, keyStr, value, true);
                    }
                }
            }
            buffer.append(getContentEnd());
            return;
        }
        buffer.append(map);
    }

    @Override
    protected void appendDetail(
            final StringBuffer buffer, final String fieldName, final Object value) {
        if (value == null) {
            appendNullText(buffer, fieldName);
            return;
        }
        if (value instanceof String || value instanceof Character) {
            appendValueAsString(buffer, value.toString());
            return;
        }
        if (value instanceof Number || value instanceof Boolean) {
            buffer.append(value);
            return;
        }
        final String valueAsString = value.toString();
        if (isJsonObject(valueAsString) || isJsonArray(valueAsString)) {
            buffer.append(value);
            return;
        }
        appendDetail(buffer, fieldName, valueAsString);
    }

    @Override
    protected void appendFieldStart(final StringBuffer buffer, final String fieldName) {
        if (fieldName == null) {
            throw new UnsupportedOperationException(
                    "NoEscapeJsonToStringStyle을 사용할 때 필드 이름은 필수입니다.");
        }
        super.appendFieldStart(buffer, FIELD_NAME_QUOTE + escape(fieldName) + FIELD_NAME_QUOTE);
    }

    private void appendValueAsString(final StringBuffer buffer, final String value) {
        buffer.append('"').append(escape(value)).append('"');
    }

    private boolean isJsonArray(final String valueAsString) {
        return valueAsString.startsWith(getArrayStart())
                && valueAsString.endsWith(getArrayEnd());
    }

    private boolean isJsonObject(final String valueAsString) {
        return valueAsString.startsWith(getContentStart())
                && valueAsString.endsWith(getContentEnd());
    }

    private String escape(String txt) {
        return txt.replace("\"", "\\\"");
    }

    @Serial
    private Object readResolve() {
        return NO_ESCAPE_JSON_STYLE;
    }
}
