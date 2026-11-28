package com.yasliks.easy_hiddify_vpn

import com.yasliks.hiddify_library_lib.utils.DnsServerAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DnsServerAddressTest {
    @Test
    fun normalizesIpv4AndIpv6Literals() {
        assertEquals("1.1.1.1", DnsServerAddress.normalize(input = " 1.1.1.1 "))
        assertEquals("2606:4700:4700::1111", DnsServerAddress.normalize(input = "2606:4700:4700::1111"))
        assertEquals("2001:db8::53", DnsServerAddress.normalize(input = "[2001:db8::53]"))
    }

    @Test
    fun rejectsIncompleteAddressesHostsPortsAndSchemes() {
        listOf(
            "",
            "1.1.1",
            "1.1.1.256",
            "01.1.1.1",
            "2001:db8:::1",
            "2001::db8::1",
            "::ffff:01.1.1.1",
            "dns.example.test",
            "1.1.1.1:53",
            "[2001:db8::53]:53",
            "udp://1.1.1.1",
        ).forEach { input ->
            assertNull(input, DnsServerAddress.normalize(input = input))
        }
    }
}
