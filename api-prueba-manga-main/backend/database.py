from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmarker, declarative_base

#Ubicacion de la Base d Datos "RUTA"

URL = "mysql+pymysql://user:pass@db:3306/comercio"
engine = create_engine(URL)
sesion = sessionmarker(autocommit=False,autoflush=False, bind=engine)
Base = declarative_base()
Base.metadata.create_all(bind=engine)

def get_bd():
    db = sesion()
    try:
        yield db
    except:
        print("error al entregar la conexion")
    finally:
        db.close()
