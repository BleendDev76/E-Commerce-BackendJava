
package cl.backend.javaSpring.usuario.mapper;

import cl.backend.javaSpring.usuario.model.RolUsuarioEnum;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class RolUsuarioConverter
        implements AttributeConverter<RolUsuarioEnum, String> {

    @Override
    public String convertToDatabaseColumn(RolUsuarioEnum rol) {

        if (rol == null) {
            return null;
        }

        return switch (rol) {
            case ADMINISTRADOR -> "Administrador";
            case VENDEDOR -> "Vendedor";
            case CLIENTE -> "Cliente";
        };
    }

    @Override
    public RolUsuarioEnum convertToEntityAttribute(String rol) {

        if (rol == null) {
            return null;
        }

        return switch (rol.trim().toLowerCase()) {
            case "administrador" -> RolUsuarioEnum.ADMINISTRADOR;
            case "vendedor" -> RolUsuarioEnum.VENDEDOR;
            case "cliente" -> RolUsuarioEnum.CLIENTE;
            default -> throw new IllegalArgumentException(
                    "Rol desconocido: " + rol);
        };
    }
}


