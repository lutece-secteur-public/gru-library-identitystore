/*
 * Copyright (c) 2002-2024, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.identitystore.v3.web.services;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.AuthorType;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.IdentityDto;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.RequestAuthor;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.crud.IdentityChangeRequest;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.service.MockIdentityTransportRest;
import fr.paris.lutece.plugins.identitystore.v3.web.service.IdentityService;
import fr.paris.lutece.plugins.identitystore.web.exception.IdentityStoreException;
import org.junit.jupiter.api.Test;

import java.io.IOException;

/**
 * Test of IdentityService (v3) using direct instantiation with a mock transport, no Spring.
 */
public class IdentityServiceTest
{
    private static final String CLIENT_CODE = "TEST";
    private final IdentityDto _identity;

    /**
     * Constructor, loads the test identity JSON.
     *
     * @throws IOException
     *             exception while reading the test resource
     */
    public IdentityServiceTest( ) throws IOException
    {
        ObjectMapper mapper = new ObjectMapper( );
        mapper.disable( DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES );
        mapper.enable( SerializationFeature.WRAP_ROOT_VALUE );

        _identity = mapper.readValue( getClass( ).getResourceAsStream( "/identity-v3.json" ), IdentityDto.class );
    }

    /**
     * Test IdentityService through a mock transport without Spring beans.
     *
     * @throws IdentityStoreException
     *             exception raised by the service
     */
    @Test
    public void testServiceThroughMockNoSpring( ) throws IdentityStoreException
    {
        MockIdentityTransportRest mockTransport = new MockIdentityTransportRest( );
        IdentityService identityServiceNoSpring = new IdentityService( mockTransport );

        callServiceMethod( identityServiceNoSpring );
    }

    /**
     * Exercises the main service methods.
     *
     * @param identityService
     *            the service to test
     * @throws IdentityStoreException
     *             exception raised by the service
     */
    private void callServiceMethod( IdentityService identityService ) throws IdentityStoreException
    {
        final RequestAuthor author = getRequestAuthor( );

        IdentityChangeRequest identityChangeRequest = new IdentityChangeRequest( );
        identityChangeRequest.setIdentity( _identity );

        try
        {
            identityService.getIdentityByCustomerId( _identity.getCustomerId( ), CLIENT_CODE, author );
            identityService.getIdentityByConnectionId( _identity.getConnectionId( ), CLIENT_CODE, author );
            identityService.updateIdentity( identityChangeRequest.getIdentity( ).getCustomerId( ), identityChangeRequest, CLIENT_CODE, author );
            identityService.createIdentity( identityChangeRequest, CLIENT_CODE, author );
        }
        catch( IdentityStoreException e )
        {
            System.out.println( "Une erreur est survenue lors des test: " + e.getMessage( ) );
        }
    }

    /**
     * Builds a request author for the tests.
     *
     * @return a request author
     */
    private static RequestAuthor getRequestAuthor( )
    {
        RequestAuthor author = new RequestAuthor( );
        author.setType( AuthorType.admin );
        author.setName( CLIENT_CODE );
        return author;
    }
}
