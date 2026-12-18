
package com.clinic.web;

import com.clinic.exception.ConflictException;
import com.clinic.exception.DuplicatePhoneException;
import com.clinic.exception.NotFoundException;
import com.clinic.exception.PatientHasAppointmentsException;
import com.clinic.web.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

// بنقول لـ Spring إن الكلاس ده مسؤول عن التعامل مع الأخطاء
// اللي بتحصل في الـ Controllers على مستوى التطبيق كله
@RestControllerAdvice
public class GlobalExceptionHandler {

    // إنشاء Logger عشان نسجل الأخطاء غير المتوقعة ونعرف تفاصيلها
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // لو حصل إن الدكتور أو المريض أو الحجز مش موجود
    // نرجع 404 Not Found ومعاها رسالة الخطأ
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    // لو حصل تعارض في قواعد المشروع، زي حجزين في نفس الوقت
    // نرجع 409 Conflict
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ConflictException e) {
        return build(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    // لو رقم تليفون المريض مستخدم قبل كده
    // نرجع 409 Conflict
    @ExceptionHandler(DuplicatePhoneException.class)
    public ResponseEntity<ErrorResponse> handleDuplicatePhone(DuplicatePhoneException e) {
        return build(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    // لو حاولنا نحذف مريض عنده مواعيد مرتبطة بيه
    // نرجع 409 Conflict ونوضح سبب منع الحذف
    @ExceptionHandler(PatientHasAppointmentsException.class)
    public ResponseEntity<ErrorResponse> handlePatientHasAppointments(
            PatientHasAppointmentsException e) {
        return build(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    // لو البيانات المرسلة فشلت في الـ Validation
    // نجمع اسم كل Field ورسالة الخطأ الخاصة بيه في Map
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        // تجهيز Map لتخزين اسم الحقل ورسالة الخطأ بتاعته
        Map<String, String> fields = new LinkedHashMap<>();
        // المرور على كل الحقول اللي فيها أخطاء Validation
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            // تخزين اسم الحقل ومعاه رسالة الخطأ
            fields.put(error.getField(), error.getDefaultMessage());
        }
        // نرجع 400 Bad Request ومعاها تفاصيل الحقول اللي فيها أخطاء
        return build(HttpStatus.BAD_REQUEST, "some fields are invalid", fields);
    }

    // لو الـ JSON اللي الـ Frontend بعته غير صحيح أو مش قابل للقراءة
    // نرجع 400 Bad Request
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException e) {
        return build(HttpStatus.BAD_REQUEST, "the request body is not valid JSON", null);
    }

    // لو قيمة اتبعتت بنوع غير النوع المطلوب
    // مثال: نبعت كلمة بدل رقم الـ ID
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return build(HttpStatus.BAD_REQUEST, "'" + e.getValue() + "' is not a valid " + e.getName(), null);
    }


    // لو حصل RuntimeException غير متوقع ومفيش Handler أكثر تحديدًا ليه
    // نسجل تفاصيل الخطأ في الـ Log ونرجع 500
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleEverythingElse(RuntimeException e) {
        // تسجيل تفاصيل الخطأ عشان نقدر نعرف سبب المشكلة أثناء التطوير
        log.error("Unexpected error", e);
        // نرجع رسالة عامة بدل ما نكشف تفاصيل داخلية للـ Frontend
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "something went wrong on our side", null);
    }


    // Method مشتركة بتجهز شكل الرد لأي Error
    // بتستقبل نوع الخطأ والرسالة وتفاصيل الحقول لو موجودة
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, Map<String, String> fields) {
        // إنشاء ErrorResponse يحتوي على بيانات الخطأ ووقت حدوثه
        ErrorResponse body = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                fields,
                LocalDateTime.now()
        );

        // إرجاع الـ HTTP Status Code ومعاه بيانات الخطأ في الـ Body
        return ResponseEntity.status(status).body(body);
    }
}
