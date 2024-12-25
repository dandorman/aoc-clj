(ns aoc.y2024.d24-test
  (:require [aoc.util :as u]
            [aoc.y2024.d24 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2024 24))

(deftest ^:flaky part-1-test
  (are [input output] (= output (part-1 input))
                      (u/input 2024 24 "example1") 4
                      (u/input 2024 24 "example2") 2024
                      input 48508229772400))

#_(deftest part-2-test
    (are [input output] (= output (part-2 input))
                        example-input 0
                        #_#_input 0))
