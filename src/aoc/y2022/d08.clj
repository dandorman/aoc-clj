(ns aoc.y2022.d08
  (:require
    [clojure.string :as str]))

(defn parse-col [s]
  (- (int s) (int \0)))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv (partial (partial mapv parse-col)))))

(defn transpose [v]
  (apply mapv vector v))

(defn visible? [trees trees-cols row-idx col-idx]
  (let [tree (get-in trees [row-idx col-idx])
        row (nth trees row-idx)
        col (nth trees-cols col-idx)
        left (subvec row 0 col-idx)
        right (subvec row (inc col-idx))
        top (subvec col 0 row-idx)
        bottom (subvec col (inc row-idx))]
     (or (< (apply max left) tree)
         (< (apply max right) tree)
         (< (apply max top) tree)
         (< (apply max bottom) tree))))

(defn part-1 [input]
  (let [trees (parse-input input)
        trees-cols (transpose trees)]
    (->> (for [row (range 1 (dec (count trees)))
               col (range 1 (dec (count (nth trees row))))]
           (visible? trees trees-cols row col))
         (filter true?)
         count
         (+ (* 4 (dec (count trees)))))))

(get-in [[1 2]] '(0 1))

(conj (list 0) 1)
(conj [0] 1)

(defn dir-score [trees tree pos coords]
  (reduce (fn [score coord]
            ; Doing a wack-a-doodle thing here where conj-ing a list vs. a
            ; vector creates a different data structure, so we can get-in the
            ; right place.
            (let [t (get-in trees (conj pos coord))]
              (if (< t tree)
                (inc score)
                (reduced (inc score)))))
          0
          coords))

(defn scenic-score [trees row col]
  (let [tree (get-in trees [row col])
        top (dir-score trees tree (list col)
                       (range (dec row) -1 -1))
        right (dir-score trees tree [row]
                         (range (inc col) (count (nth trees row))))
        bottom (dir-score trees tree (list col)
                          (range (inc row) (count trees)))
        left (dir-score trees tree [row]
                        (range (dec col) -1 -1))]
    (* top right bottom left)))

(defn part-2 [input]
  (let [trees (parse-input input)]
    (->> (for [row (range 1 (dec (count trees)))
               col (range 1 (dec (count (nth trees row))))]
           (scenic-score trees row col))
         (apply max))))
