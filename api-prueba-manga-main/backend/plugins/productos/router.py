from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from database import get_bd
from models import Producto
from pydantic import BaseModel
router = APIRouter(prefix="/productos", tags=["Productos"])

class ProdNuevo(BaseModel):
    nombre: str
    precio: float

@router.get("/listar")
def listarProductos(db: Session = Depends(get_bd)):
    produtos = db.query(Producto).all()
    return produtos

@router.post("/agregar")
def grabar(datos:ProdNuevo, db: Session = Depends(get_bd)):
    try:
        nuevo_producto = Producto(
            nombre= datos.nombre,
            precio = datos.precio
        )
        db.add(nuevo_producto)
        db.commit()
        db.refresh(nuevo_producto)
        return nuevo_producto
    except:
        db.rollback()
        raise HTTPException(status_code=500,detail="no grabo")