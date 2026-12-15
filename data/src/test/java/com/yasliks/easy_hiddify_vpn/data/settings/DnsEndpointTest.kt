package com.yasliks.easy_hiddify_vpn.data.settings

import com.yasliks.hiddify_library_lib.utils.DnsEndpoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DnsEndpointTest {
    @Test
    fun normalizesPlainAddressesAndSupportedTransports() {
        assertEquals("udp://1.1.1.1", DnsEndpoint.normalize(input = " 1.1.1.1 "))
        assertEquals("udp://[2606:4700:4700::1111]", DnsEndpoint.normalize(input = "2606:4700:4700::1111"))
        assertEquals("tcp://1.1.1.1:5353", DnsEndpoint.normalize(input = "tcp://1.1.1.1:5353"))
        assertEquals("https://dns.google/dns-query", DnsEndpoint.normalize(input = "https://DNS.Google"))
        assertEquals("local", DnsEndpoint.normalize(input = "LOCAL"))
    }

    @Test
    fun rejectsAmbiguousOrUnsupportedEndpoints() {
        assertNull(DnsEndpoint.normalize(input = "http://dns.google/dns-query"))
        assertNull(DnsEndpoint.normalize(input = "https://user:pass@dns.google/dns-query"))
        assertNull(DnsEndpoint.normalize(input = "udp://1.1.1.1:65536"))
        assertNull(DnsEndpoint.normalize(input = "tcp://1.1.1.1/dns-query"))
        assertNull(DnsEndpoint.normalize(input = "https://dns.google/dns-query#fragment"))
    }
}
