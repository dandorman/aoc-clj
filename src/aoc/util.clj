(ns aoc.util
  (:require [net.cgrand.xforms :as x]
            [clojure.string :as str]
            [clojure.java.io :as io]))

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
