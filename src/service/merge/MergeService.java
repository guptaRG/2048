package service.merge;

import entity.TileEntity;

import java.util.List;

public interface MergeService {
    List<TileEntity> mergeTiles(List<TileEntity> tiles);
}
