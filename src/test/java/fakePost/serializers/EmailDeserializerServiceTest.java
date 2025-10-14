package fakePost.serializers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EmailDeserializerServiceTest {

    @InjectMocks
    private EmailDeserializerService emailDeserializerService;

    @BeforeEach
    void setUp() {
        emailDeserializerService = new EmailDeserializerService();
    }

    @Test
    void testDeserializeSimpleTextEmail() throws Exception {
        String rawEmailContent = """
                From: sender@example.com
                To: recipient@example.com
                Subject: Test Subject
                Content-Type: text/plain
                
                This is a simple text email body.
                """;

        Email result = emailDeserializerService.deserialize(rawEmailContent);

        assertNotNull(result);
        assertEquals("sender@example.com", result.sender());
        assertEquals("recipient@example.com", result.recipient());
        assertEquals("This is a simple text email body.", result.body().trim());
    }

    @Test
    void testDeserializeMultipartEmail() throws Exception {
        String rawEmailContent = String.format("""
                From: cleora.buckridge@acmecorp.com
                To: tanna.gusikowski@customer.org
                Cc: mei.kuvalis@client.com
                Subject: [ALERT] synthesize capacitor
                Date: Thu, 25 Sep 2025 18:36:37 +0000
                Message-ID: <jxnumsaucfqj9382@business.org>
                In-Reply-To: <nyzwedhitqx7ogog@acmecorp.com>
                References: <nyzwedhitqx7ogog@acmecorp.com>
                MIME-Version: 1.0
                Content-Type: multipart/mixed; boundary="----=_Part_122703_7047450193.507332"
          
                ------=_Part_122703_7047450193.507332
                Content-Type: text/html; charset=UTF-8
                Content-Transfer-Encoding: 7bit
          
                <!DOCTYPE html>
                <html>
                <head>
                <meta charset="UTF-8">
                </head>
                <body style="font-family: Arial, sans-serif;">
                <p>Hello,</p>
                <p>Distinctio quibusdam quas ex. Hic vel magnam vero sequi corrupti.</p>
                <p>Quos tempore necessitatibus inventore. Libero inventore ab asperiores eveniet. Ad porro autem aperiam optio aliquam. Dolor odio impedit aperiam adipisci dicta inventore.</p>
                <p>Thanks,<br>
                <strong>Melony Hane</strong></p>
                </body>
                </html>
          
                ------=_Part_122703_7047450193.507332
                Content-Type: text/javascript; name="quisquam_doloribus/beatae.wav"
                Content-Transfer-Encoding: base64
                Content-Disposition: attachment; filename="quisquam_doloribus/beatae.wav"
          
                TmVzY2l1bnQgaGljIGNvbnNlcXV1bnR1ciBuZXNjaXVudCByZXBlbGxhdC4gRG9sb3JpYnVzIG9m
                ZmljaWlzIGxhYm9yaW9zYW0gYWQuIEFwZXJpYW0gYWxpcXVhbSBpbmNpZHVudCBibGFuZGl0aWlz
                IGRpc3RpbmN0aW8gbm9zdHJ1bSB1dC4gU2FlcGUgcmVwZWxsZW5kdXMgZXJyb3IgcGVyc3BpY2lh
                dGlzIGV4Y2VwdHVyaSByZWN1c2FuZGFlIG5hbS4gQXQgZG9sb3J1bSBleHBsaWNhYm8uIENvbnNl
                cXVhdHVyIGluIGFzcGVyaW9yZXMgb2ZmaWNpYS4=
          
                ------=_Part_122703_7047450193.507332
                Content-Type: model/example; name="architecto_repudiandae/autem.js"
                Content-Transfer-Encoding: base64
                Content-Disposition: attachment; filename="architecto_repudiandae/autem.js"
          
                U2VxdWkgbm9uIGlsbHVtIGluIHRlbXBvcmEuIEFtZXQgbmVtbyBjb21tb2RpIGFkLiBFYSBjb25z
                ZXF1YXR1ciBwcm92aWRlbnQgZG9sb3JlcyBvZmZpY2lhIGNvcnJ1cHRpLiBOdWxsYSBkb2xvcmVt
                IHZlbmlhbSB0b3RhbSBtYWlvcmVzIHF1aXMuIEJlYXRhZSBuZXF1ZSBlYXJ1bSBwbGFjZWF0IGVz
                c2UuIEFsaWFzIGlwc3VtIGFuaW1pIHN1bnQgZG9sb3JlbXF1ZSBhdC4gSWQgcXVpIHRlbXBvcmUg
                Y29ycG9yaXMgdm9sdXB0YXR1bSBpbGxvIGRlc2VydW50IHZlbGl0Lg==
          
                ------=_Part_122703_7047450193.507332
                Content-Type: multipart/form-data; name="odit_cupiditate/deserunt.png"
                Content-Transfer-Encoding: base64
                Content-Disposition: attachment; filename="odit_cupiditate/deserunt.png"
          
                TW9sZXN0aWFlIHVuZGUgcXVhbSBkb2xvcmVzIG9mZmljaWlzLiBJbnZlbnRvcmUgYWRpcGlzY2kg
                bWluaW1hIHJlbS4gQXNwZXJuYXR1ciBxdW9zIHVuZGUgaWxsdW0gc2ludCBuYXR1cy4gSW1wZWRp
                dCBpdXN0byBxdWFzaSBzaXQgZXN0IHZlbmlhbS4gTm9uIGR1Y2ltdXMgc2FwaWVudGUgZWFydW0g
                c2VkIGRpc3RpbmN0aW8gdXQgYWxpcXVpZC4=
          
                ------=_Part_122703_7047450193.507332--
                """);

        Email result = emailDeserializerService.deserialize(rawEmailContent);
        String expectedBody = """
                <!DOCTYPE html>
                <html>
                <head>
                <meta charset="UTF-8">
                </head>
                <body style="font-family: Arial, sans-serif;">
                <p>Hello,</p>
                <p>Distinctio quibusdam quas ex. Hic vel magnam vero sequi corrupti.</p>
                <p>Quos tempore necessitatibus inventore. Libero inventore ab asperiores eveniet. Ad porro autem aperiam optio aliquam. Dolor odio impedit aperiam adipisci dicta inventore.</p>
                <p>Thanks,<br>
                <strong>Melony Hane</strong></p>
                </body>
                </html>
                """;

        assertNotNull(result);
        assertEquals("cleora.buckridge@acmecorp.com", result.sender());
        assertEquals("tanna.gusikowski@customer.org", result.recipient());
        assertEquals(expectedBody, result.body());
    }
}
