(ns aoc.util
  (:require [net.cgrand.xforms :as x]
            [clojure.math :as math]
            [clojure.string :as str]
            [clojure.java.io :as io]
            [dom-top.core :refer [loopr]]))

(defn input
  ([year day]
   (input year day "input"))
  ([year day name]
   (slurp (io/resource (format "%4d/%02d/%s" year day name)))))

(defn contiguous-lines
  "Splits a multi-line string comprised of chunks separated by multiple
  line breaks into a vector of vectors of lines.

  For example, given `input` equal to this:

  ```
  123
  456

  789
  012
  ```

  `(contiguous-lines input)` will produce:

  ```edn
  [[\"123\" \"456\"]
   [\"789\" \"012\"]]
  ```"
  [input]
  (into []
        (comp
          (partition-by empty?)
          (x/partition 1 2)
          (mapcat identity))
        (str/split-lines input)))

(defn transpose
  "Transposes a vector.

  Example:
  ```
  (transpose [[1 2 3] [4 5 6]])
  => [[1 4] [2 5] [3 6]]"
  [v]
  (into [] (apply (partial map vector) v)))

(defn max-multiple
  "Helper function for `digits`. Returns the max multiple of 10 to start dividing n by when calculating its digits."
  [n]
  (loop [last-divisor 1
         divisor 1]
    (if (< n divisor)
      last-divisor
      (recur divisor (* 10 divisor)))))

(defn digits
  "Returns a vector of the digits comprising `n`."
  [n]
  {:pre [(nat-int? n)]}
  (loop [n n
         digits (transient [])
         divisor (max-multiple n)]
    (if (< divisor 1)
      (persistent! digits)
      (let [digit (quot n divisor)
            n' (rem n divisor)]
        (recur n' (conj! digits digit) (/ divisor 10))))))

(defn char->long
  "Convert a char to the equivalent digit. Only works for chars that map to a digit between 0 and 9 inclusive."
  [c]
  {:post [(<= 0 % 9)]}
  (- (long c) 48))

(defn digits->long
  "Covert a sequence of digits (longs) into a single long."
  [digits]
  (->> digits
       vec
       rseq
       (transduce (map-indexed (fn [idx digit]
                                 (* digit (long (math/pow 10 idx)))))
                  +)))

(defn gcd
  "Returns the greatest common divisor of the two given integers.

  Based on the [Euclidean algorithm](https://en.wikipedia.org/wiki/Greatest_common_divisor#Euclidean_algorithm)."
  [a b]
  (let [a (abs a)
        b (abs b)
        a' (if (< b a) a b)
        b' (if (< b a) b a)]
    (if (= b' 1)
      b'
      (let [r (rem a' b')]
        (if (zero? r)
          b'
          (recur b' r))))))

;; grid

(defn str->grid
  "Converts a multi-line string into a vector of vectors of chars,
  where each inner vector is a row corresponding to a line from the
  string."
  [s]
  (let [grid (->> s
                  str/split-lines
                  (mapv vec))]
    (with-meta grid {:height (count grid)
                     :width (count (first grid))})))

(defn on-grid?
  "Whether the given position is on the grid."
  [grid [row col]]
  (let [height (or (-> grid meta :height) (count grid))
        width (or (-> grid meta :width) (count (first grid)))]
    (and (< -1 row height)
         (< -1 col width))))

(defn grid-seq
  "Returns a lazy seq of tuples of the form [value [row col]]."
  [grid]
  (for [row (range 0 (-> grid meta :height))
        col (range 0 (-> grid meta :width))
        :let [pos [row col]
              value (get-in grid pos)]]
    [value pos]))

(defn grid-neighbors
  "Returns all the neighbors (orthogonal and diagonal) of a grid coordinate.
  May not always be eight for neighbors on the edges or in corners."
  [grid [row col]]
  (for [r (range (dec row) (+ row 2))
        c (range (dec col) (+ col 2))
        :let [value (get-in grid [r c])]
        :when (and (not (and (= r row) (= c col)))
                   value)]
    value))

(defn map-grid
  "Returns a new grid of the same dimensions of the given grid. Each
  element in the new grid is the result of calling `f` on the
  corresponding element of the grid. `f` takes two parameters: the
  element from the source grid, and the position of that element in the
  grid (`[row col]`)."
  [f grid]
  (with-meta
    (reduce (fn [grid' row-idx]
              (conj
                grid'
                (reduce (fn [row col-idx]
                          (let [pos [row-idx col-idx]]
                            (conj row (f (get-in grid pos) pos))))
                        []
                        (range (count (nth grid row-idx))))))
            []
            (range (count grid)))
    (meta grid)))

(defn grid-height
  "Returns the height (number of rows) of the grid. Uses the metadata
  from `str->grid` when available."
  [grid]
  (or (-> grid meta :height) (count grid)))

(defn grid-width
  "Returns the width (number of columns) of the grid. Uses the metadata
  from `str->grid` when available."
  [grid]
  (or (-> grid meta :width) (count (first grid))))

(defn pos-of
  "Returns the `[row col]` position of the first element in the grid
  that returns true for the given predicate function. Returns nil if
  there's no matching element.

  `pred` can be a function of one or two parameters.
  - The single-argument-version receives the element.
  - The two-argument-version receives the element and the `[row col]`
    of the element."
  [pred grid]
  (let [arity (atom nil)
        pred' (fn [el pos]
                (case @arity
                  2 (pred el pos)
                  1 (pred el)
                  (try
                    (let [result (pred el pos)]
                      (reset! arity 2)
                      result)
                    (catch clojure.lang.ArityException _
                      (let [result (pred el)]
                        (reset! arity 1)
                        result)))))]
    (loopr [_ nil]
           [row (range (grid-height grid))
            col (range (grid-width grid))]
           (let [pos [row col]]
             (if (pred' (get-in grid pos) pos)
               pos
               (recur nil))))))

(defn rotate-grid
  "Rotates a square grid a quarter-turn clockwise."
  [grid]
  {:pre [(= (grid-height grid) (grid-width grid))]}
  (with-meta
    (mapv (fn [col]
            (mapv (fn [row]
                    (get-in grid [row col]))
                  (range (dec (count grid)) -1 -1)))
          (range (count grid)))
    (meta grid)))

(defn flip-grid
  "Flips a grid horizontally."
  [grid]
  (mapv (comp vec reverse) grid))

(defn print-grid [grid]
  (doseq [row (range (grid-height grid))]
    (doseq [col (range (grid-width grid))]
      (print (get-in grid [row col])))
    (println)))

;; /grid

(defn index-of
  ([pred seq]
   (index-of pred 0 seq))
  ([pred n seq]
   (->> (range n (count seq))
        (filter #(pred (nth seq %)))
        first)))

(defn last-index-of
  ([pred seq]
   (last-index-of pred (dec (count seq)) seq))
  ([pred n seq]
   (->> (range n 0 -1)
        (filter #(pred (nth seq %)))
        first)))
