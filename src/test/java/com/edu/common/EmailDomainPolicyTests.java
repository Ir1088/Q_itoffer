package com.edu.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailDomainPolicyTests {
    @Test
    void acceptsCommonProvidersAndRejectsUnknownDomains() {
        assertTrue(EmailDomainPolicy.isSupported("student@qq.com"));
        assertTrue(EmailDomainPolicy.isSupported("Name.Surname@GMAIL.COM"));
        assertTrue(EmailDomainPolicy.isSupported("candidate@163.com"));
        assertFalse(EmailDomainPolicy.isSupported("250@456.com"));
        assertFalse(EmailDomainPolicy.isSupported("not-an-email"));
    }
}
