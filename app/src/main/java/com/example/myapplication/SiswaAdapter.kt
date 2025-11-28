import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.myapplication.R

// Data Class untuk Menyimpan Data Siswa
data class Siswa(
    val nis: String,
    val nama: String,
    val jk: String,
    val alamat: String,
    val tgllahir: String
)

class SiswaAdapter(
    context: Context,
    private val siswaList: List<Siswa>,
    private val listener: OnActionClickListener
) : ArrayAdapter<Siswa>(context, R.layout.row_item, siswaList) {

    interface OnActionClickListener {
        fun onEdit(siswa: Siswa)
        fun onDelete(siswa: Siswa)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.row_item, parent, false)

        val field1Text = view.findViewById<TextView>(R.id.field1Text) // NIS
        val field2Text = view.findViewById<TextView>(R.id.field2Text) // Nama Siswa
        val field3Text = view.findViewById<TextView>(R.id.field3Text) // Jenis Kelamin (JK)
        val field4Text = view.findViewById<TextView>(R.id.field4Text) // Alamat
        val field5Text = view.findViewById<TextView>(R.id.field5Text) // Tanggal Lahir
        val buttonEdit = view.findViewById<View>(R.id.buttonEdit)
        val buttonHapus = view.findViewById<View>(R.id.buttonHapus)

        val siswa = siswaList[position]

        field1Text.text = siswa.nis
        field2Text.text = siswa.nama
        field3Text.text = siswa.jk
        field4Text.text = siswa.alamat
        field5Text.text = siswa.tgllahir

        buttonEdit.setOnClickListener {
            listener.onEdit(siswa)
        }

        buttonHapus.setOnClickListener {
            listener.onDelete(siswa)
        }

        return view
    }
}