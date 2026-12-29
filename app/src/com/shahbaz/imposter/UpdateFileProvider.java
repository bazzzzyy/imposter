package com.shahbaz.imposter;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;
/** Minimal FileProvider equivalent (no AndroidX): serves only the
 *  downloaded update APK from cacheDir/updates to the system installer. */
public class UpdateFileProvider extends ContentProvider {
    static File updateFile(android.content.Context c){ return new File(new File(c.getCacheDir(),"updates"),"imposter-update.apk"); }
    static Uri updateUri(){ return Uri.parse("content://com.shahbaz.imposter.fileprovider/imposter-update.apk"); }
    @Override public boolean onCreate(){ return true; }
    @Override public String getType(Uri uri){ return "application/vnd.android.package-archive"; }
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
        File f=updateFile(getContext());
        if(!f.exists()) throw new FileNotFoundException(uri.toString());
        return ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Cursor query(Uri uri,String[] proj,String sel,String[] args,String sort){
        File f=updateFile(getContext());
        MatrixCursor c=new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE});
        c.addRow(new Object[]{"imposter-update.apk",f.exists()?f.length():0});
        return c;
    }
    @Override public Uri insert(Uri u,ContentValues v){ throw new UnsupportedOperationException(); }
    @Override public int delete(Uri u,String s,String[] a){ throw new UnsupportedOperationException(); }
    @Override public int update(Uri u,ContentValues v,String s,String[] a){ throw new UnsupportedOperationException(); }
}
